#!/usr/bin/env python3
"""Escribe la seccion de una compilacion en CHANGELOG.md.

Junta las secciones de main y las de la rama "changelog" (sin duplicar),
anade "## build-<n>" si falta y deja el archivo ordenado de mas nueva a mas vieja.

Uso:
  changelog_section.py --tag build-56 --subject-file subject.txt \
      --main-file changelog_main.md --file CHANGELOG.md
"""

import io
import os
import re
import sys

SECCION = re.compile(r"(?m)^## ")


def leer(ruta):
    if not os.path.exists(ruta):
        return ""
    return io.open(ruta, encoding="utf-8").read()


def separar(texto):
    """Devuelve (cabecera, [(titulo, bloque)]) de un CHANGELOG."""
    encontrado = SECCION.search(texto)
    if not encontrado:
        return texto.rstrip() + "\n\n", []
    cabecera = texto[:encontrado.start()]
    cuerpo = texto[encontrado.start():]
    secciones = []
    for parte in re.split(r"(?m)^(?=## )", cuerpo):
        parte = parte.strip("\n")
        if not parte:
            continue
        titulo = parte.splitlines()[0].strip()
        secciones.append((titulo, parte))
    return cabecera, secciones


def numero(titulo):
    hallado = re.search(r"(\d+)", titulo)
    return int(hallado.group(1)) if hallado else 0


def opcion(nombre):
    if nombre in sys.argv:
        return sys.argv[sys.argv.index(nombre) + 1]
    return None


def main():
    tag = opcion("--tag")
    archivo = opcion("--file") or "CHANGELOG.md"
    if not tag:
        raise SystemExit("Falta --tag")

    asunto = leer(opcion("--subject-file") or "").strip()
    asunto = asunto or "Cambios de esta compilacion."

    base_cabecera, base = separar(leer(archivo))
    main_cabecera, de_main = separar(leer(opcion("--main-file") or ""))

    cabecera = base_cabecera if base_cabecera.strip() else main_cabecera

    secciones = list(base)
    titulos = [titulo for titulo, _ in secciones]
    for titulo, bloque in de_main:
        if titulo not in titulos:
            secciones.append((titulo, bloque))
            titulos.append(titulo)

    nuevo = "## " + tag
    if nuevo not in titulos:
        secciones.append((nuevo, nuevo + "\n\n- " + asunto))

    secciones.sort(key=lambda par: numero(par[0]), reverse=True)

    salida = cabecera.rstrip() + "\n\n"
    salida += "\n\n".join(bloque for _, bloque in secciones)
    io.open(archivo, "w", encoding="utf-8", newline="\n").write(salida.rstrip() + "\n")
    print("CHANGELOG.md actualizado con " + tag + " (" + str(len(secciones)) + " secciones)")


if __name__ == "__main__":
    main()
