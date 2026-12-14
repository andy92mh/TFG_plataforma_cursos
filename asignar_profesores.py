
import csv
from pathlib import Path

# Ubicación del CSV original
archivo_entrada = Path("src/main/resources/Online_Courses.csv")

# Nuevo archivo generado
archivo_salida = Path("src/main/resources/Online_Courses_con_profesores.csv")

# Detectar el formato del CSV
with open(archivo_entrada, "r", encoding="utf-8-sig", newline="") as fichero:
    muestra = fichero.read(8192)
    fichero.seek(0)

    dialecto = csv.Sniffer().sniff(muestra)

    lector = csv.DictReader(fichero, dialect=dialecto)

    columnas = list(lector.fieldnames)

    # Comprobar si la columna ya existe
    if "ProfesorEmail" not in columnas:
        columnas.append("ProfesorEmail")

    filas = list(lector)

# Asignar profesores de forma equilibrada
for i, fila in enumerate(filas):
    profesor = (i % 20) + 1
    fila["ProfesorEmail"] = f"profesor{profesor}@demo.com"

# Guardar el nuevo CSV
with open(archivo_salida, "w", encoding="utf-8-sig", newline="") as fichero:
    escritor = csv.DictWriter(
        fichero,
        fieldnames=columnas,
        dialect=dialecto,
        extrasaction="ignore"
    )

    escritor.writeheader()
    escritor.writerows(filas)

print(f"Cursos procesados: {len(filas)}")
print("Profesores asignados: 20")
print(f"Archivo generado: {archivo_salida}")
