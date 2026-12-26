#pragma once
#include <string>

typedef void (*GzipProgressFn)(int percent, void* ctx);

// Descomprime un archivo .gz a un archivo de salida sin dependencias externas.
// Devuelve true si todo salio bien; si falla, errMsg contiene un mensaje en espanol.
bool GzipDecompress(const std::wstring& inPath, const std::wstring& outPath, std::wstring& errMsg, GzipProgressFn progress, void* ctx);
