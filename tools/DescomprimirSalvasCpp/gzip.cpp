#include "gzip.h"
#include <cstdio>
#include <cstdint>
#include <vector>

namespace {

struct BitReader {
    const uint8_t* data;
    size_t size;
    size_t pos;
    int bitsLeft;
    int bitBuf;
};

bool GetBit(BitReader& br, int& bit) {
    if (br.bitsLeft == 0) {
        if (br.pos >= br.size) return false;
        br.bitBuf = br.data[br.pos++];
        br.bitsLeft = 8;
    }
    bit = br.bitBuf & 1;
    br.bitBuf >>= 1;
    br.bitsLeft--;
    return true;
}

bool GetBits(BitReader& br, int n, int& v) {
    v = 0;
    for (int i = 0; i < n; i++) {
        int b;
        if (!GetBit(br, b)) return false;
        if (b) v |= (1 << i);
    }
    return true;
}

struct HuffTable {
    std::vector<int> sym;
    std::vector<int> len;
};

int MaxCodeLen(const std::vector<uint8_t>& cl, int n) {
    int m = 0;
    for (int i = 0; i < n; i++) if (cl[i] > m) m = cl[i];
    return m;
}

bool BuildTable(const std::vector<uint8_t>& cl, int n, int maxLen, HuffTable& t) {
    if (maxLen < 1) maxLen = 1;
    if (maxLen > 15) return false;
    int count[16] = {0};
    int start[17] = {0};
    std::vector<int> codes((size_t)n, 0);
    for (int i = 0; i < n; i++) {
        if (cl[i] > 0) {
            if (cl[i] > maxLen) return false;
            count[cl[i]]++;
        }
    }
    int code = 0;
    for (int i = 1; i <= maxLen; i++) {
        code = (code + count[i - 1]) * 2;
        start[i] = code;
    }
    for (int i = 0; i < n; i++) {
        if (cl[i] > 0) {
            codes[i] = start[cl[i]];
            start[cl[i]]++;
        }
    }
    size_t size = (size_t)1 << maxLen;
    t.sym.assign(size, 0);
    t.len.assign(size, 0);
    for (int i = 0; i < n; i++) {
        if (cl[i] > 0) {
            int shift = maxLen - cl[i];
            int c = codes[i] << shift;
            int step = 1 << shift;
            if (c < 0 || (size_t)(c + step) > size) return false;
            for (int j = c; j < c + step; j++) {
                t.sym[(size_t)j] = i;
                t.len[(size_t)j] = cl[i];
            }
        }
    }
    return true;
}

bool DecodeSymbol(BitReader& br, const HuffTable& t, int maxLen, int& sym) {
    BitReader save = br;
    int code = 0;
    for (int i = 0; i < maxLen; i++) {
        int b;
        if (!GetBit(br, b)) return false;
        code = code * 2 + b;
    }
    br = save;
    if (code < 0 || (size_t)code >= t.sym.size()) return false;
    int len = t.len[(size_t)code];
    if (len <= 0) return false;
    sym = t.sym[(size_t)code];
    for (int i = 0; i < len; i++) {
        int b;
        if (!GetBit(br, b)) return false;
    }
    return true;
}

const int kLBase[29] = {3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 15, 17, 19, 23, 27, 31, 35, 43, 51, 59, 67, 83, 99, 115, 131, 163, 195, 227, 258};
const int kLExtra[29] = {0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 5, 0};
const int kDBase[30] = {1, 2, 3, 4, 5, 7, 9, 13, 17, 25, 33, 49, 65, 97, 129, 193, 257, 385, 513, 769, 1025, 1537, 2049, 3073, 4097, 6145, 8193, 12289, 16385, 24577};
const int kDExtra[30] = {0, 0, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10, 11, 11, 12, 12, 13, 13};

} // namespace

bool GzipDecompress(const std::wstring& inPath, const std::wstring& outPath, std::wstring& errMsg, GzipProgressFn progress, void* ctx, volatile bool* cancelFlag) {
    FILE* f = nullptr;
    if (_wfopen_s(&f, inPath.c_str(), L"rb") != 0 || !f) {
        errMsg = L"No se pudo leer el archivo comprimido.";
        return false;
    }
    _fseeki64(f, 0, SEEK_END);
    long long fsize64 = _ftelli64(f);
    _fseeki64(f, 0, SEEK_SET);
    if (fsize64 < 18 || fsize64 > 0x7FFFFFFFLL) {
        fclose(f);
        errMsg = L"El archivo no es una salva .json.gz valida.";
        return false;
    }
    size_t fsize = (size_t)fsize64;
    std::vector<uint8_t> data(fsize);
    if (fread(data.data(), 1, fsize, f) != fsize) {
        fclose(f);
        errMsg = L"No se pudo leer el archivo comprimido.";
        return false;
    }
    fclose(f);

    const wchar_t* kInvalid = L"El archivo no es una salva .json.gz valida.";
    if (data[0] != 0x1F || data[1] != 0x8B || data[2] != 8) {
        errMsg = kInvalid;
        return false;
    }
    int flags = data[3];
    size_t pos = 10;
    if (flags & 4) {
        if (pos + 2 > fsize) { errMsg = kInvalid; return false; }
        int xlen = data[pos] | (data[pos + 1] << 8);
        pos += 2 + (size_t)xlen;
    }
    if (flags & 8) { while (pos < fsize && data[pos] != 0) pos++; pos++; }
    if (flags & 16) { while (pos < fsize && data[pos] != 0) pos++; pos++; }
    if (flags & 2) pos += 2;
    if (pos >= fsize) { errMsg = kInvalid; return false; }

    uint32_t outTotal = (uint32_t)data[fsize - 4] | ((uint32_t)data[fsize - 3] << 8) |
                        ((uint32_t)data[fsize - 2] << 16) | ((uint32_t)data[fsize - 1] << 24);

    BitReader br{ data.data(), fsize, pos, 0, 0 };
    std::vector<uint8_t> out;
    if (outTotal > 0 && outTotal < (1u << 30)) out.reserve(outTotal);
    else out.reserve(65536);
    int lastPct = -1;

    bool done = false;
    while (!done) {
        int bfinal = 0, btype = 0;
        if (!GetBit(br, bfinal)) { errMsg = kInvalid; return false; }
        if (!GetBits(br, 2, btype)) { errMsg = kInvalid; return false; }
        if (btype == 0) {
            br.bitsLeft = 0;
            if (br.pos + 4 > br.size) { errMsg = kInvalid; return false; }
            int ln = br.data[br.pos] | (br.data[br.pos + 1] << 8);
            int nln = br.data[br.pos + 2] | (br.data[br.pos + 3] << 8);
            br.pos += 4;
            if ((ln ^ 0xFFFF) != nln) { errMsg = kInvalid; return false; }
            if (br.pos + (size_t)ln > br.size) { errMsg = kInvalid; return false; }
            for (int k = 0; k < ln; k++) out.push_back(br.data[br.pos++]);
        } else if (btype == 1 || btype == 2) {
            std::vector<uint8_t> clLit, clDist;
            int nLit = 0, nDist = 0;
            if (btype == 1) {
                nLit = 288; nDist = 32;
                clLit.assign(nLit, 8);
                for (int i = 144; i <= 255; i++) clLit[i] = 9;
                for (int i = 256; i <= 279; i++) clLit[i] = 7;
                clDist.assign(nDist, 5);
            } else {
                int hlit = 0, hdist = 0, hclen = 0;
                if (!GetBits(br, 5, hlit) || !GetBits(br, 5, hdist) || !GetBits(br, 4, hclen)) { errMsg = kInvalid; return false; }
                nLit = hlit + 257; nDist = hdist + 1; int ncl = hclen + 4;
                static const int clOrder[19] = {16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15};
                std::vector<uint8_t> cllens(19, 0);
                for (int ci = 0; ci < ncl; ci++) {
                    int v = 0;
                    if (!GetBits(br, 3, v)) { errMsg = kInvalid; return false; }
                    cllens[clOrder[ci]] = (uint8_t)v;
                }
                int maxCl = MaxCodeLen(cllens, 19);
                if (maxCl == 0) { errMsg = kInvalid; return false; }
                HuffTable clT;
                if (!BuildTable(cllens, 19, maxCl, clT)) { errMsg = kInvalid; return false; }
                clLit.assign((size_t)nLit, 0);
                clDist.assign((size_t)nDist, 0);
                int idx = 0;
                while (idx < nLit + nDist) {
                    int sym = 0, extra = 0;
                    if (!DecodeSymbol(br, clT, maxCl, sym)) { errMsg = kInvalid; return false; }
                    if (sym < 16) {
                        if (idx < nLit) clLit[idx] = (uint8_t)sym; else clDist[idx - nLit] = (uint8_t)sym;
                        idx++;
                    } else if (sym == 16) {
                        if (!GetBits(br, 2, extra)) { errMsg = kInvalid; return false; }
                        int rep = extra + 3;
                        uint8_t prev = 0;
                        if (idx > 0) prev = (idx - 1 < nLit) ? clLit[idx - 1] : clDist[idx - 1 - nLit];
                        for (int ri = 0; ri < rep; ri++) {
                            if (idx < nLit) clLit[idx] = prev; else clDist[idx - nLit] = prev;
                            idx++;
                        }
                    } else if (sym == 17) {
                        if (!GetBits(br, 3, extra)) { errMsg = kInvalid; return false; }
                        int rep = extra + 3;
                        for (int ri = 0; ri < rep; ri++) {
                            if (idx < nLit) clLit[idx] = 0; else clDist[idx - nLit] = 0;
                            idx++;
                        }
                    } else if (sym == 18) {
                        if (!GetBits(br, 7, extra)) { errMsg = kInvalid; return false; }
                        int rep = extra + 11;
                        for (int ri = 0; ri < rep; ri++) {
                            if (idx < nLit) clLit[idx] = 0; else clDist[idx - nLit] = 0;
                            idx++;
                        }
                    }
                }
            }
            int maxLit = MaxCodeLen(clLit, nLit);
            int maxDist = MaxCodeLen(clDist, nDist);
            if (maxLit == 0) maxLit = 1;
            if (maxDist == 0) maxDist = 1;
            HuffTable litT, distT;
            if (!BuildTable(clLit, nLit, maxLit, litT)) { errMsg = kInvalid; return false; }
            if (!BuildTable(clDist, nDist, maxDist, distT)) { errMsg = kInvalid; return false; }

            bool doneBlock = false;
            while (!doneBlock) {
                int sym = 0;
                if (!DecodeSymbol(br, litT, maxLit, sym)) { errMsg = kInvalid; return false; }
                if (sym < 256) {
                    out.push_back((uint8_t)sym);
                } else if (sym == 256) {
                    doneBlock = true;
                } else {
                    if (sym > 285) { errMsg = kInvalid; return false; }
                    int lcode = sym - 257;
                    int extraLen = 0;
                    if (!GetBits(br, kLExtra[lcode], extraLen)) { errMsg = kInvalid; return false; }
                    int length = kLBase[lcode] + extraLen;
                    int dsym = 0;
                    if (!DecodeSymbol(br, distT, maxDist, dsym)) { errMsg = kInvalid; return false; }
                    if (dsym > 29) { errMsg = kInvalid; return false; }
                    int extraDist = 0;
                    if (!GetBits(br, kDExtra[dsym], extraDist)) { errMsg = kInvalid; return false; }
                    int distance = kDBase[dsym] + extraDist;
                    if (distance <= 0 || (size_t)distance > out.size()) { errMsg = kInvalid; return false; }
                    for (int i = 0; i < length; i++) {
                        out.push_back(out[out.size() - (size_t)distance]);
                    }
                }
                if (cancelFlag && *cancelFlag) { errMsg = L"Descompresion cancelada."; return false; }
                if (progress && outTotal > 0 && (out.size() & 0x3FFF) == 0) {
                    int pct = (int)((uint64_t)out.size() * 100 / outTotal);
                    if (pct > 99) pct = 99;
                    if (pct != lastPct) { lastPct = pct; progress(pct, ctx); }
                }
            }
        } else {
            errMsg = kInvalid;
            return false;
        }
        if (bfinal) done = true;
    }

    if (progress) progress(100, ctx);
    FILE* fo = nullptr;
    if (_wfopen_s(&fo, outPath.c_str(), L"wb") != 0 || !fo) {
        errMsg = L"No se pudo crear el archivo de salida. Verifica la carpeta de destino.";
        return false;
    }
    bool wok = true;
    if (!out.empty()) wok = fwrite(out.data(), 1, out.size(), fo) == out.size();
    if (fclose(fo) != 0) wok = false;
    if (!wok) {
        _wremove(outPath.c_str());
        errMsg = L"No se pudo escribir el archivo de salida.";
        return false;
    }
    return true;
}

