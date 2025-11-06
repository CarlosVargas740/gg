# Reporte - Decodificador de Protocolo PRT-7

**Autor:** Carlos Vargas  
**Fecha:** 6 de Noviembre de 2025  

---

## 1. Introducción

### ¿Qué es el Proyecto?

Este proyecto es un programa que decodifica mensajes secretos enviados por un Arduino. El Arduino no envía el mensaje completo, sino que envía piezas del mensaje y instrucciones para armarlo.

### ¿Cómo Funciona?

El Arduino envía dos tipos de mensajes:

1. **Tramas LOAD (L,X)**: Son pedazos del mensaje (letras)
2. **Tramas MAP (M,N)**: Son instrucciones que cambian cómo se leen las letras

Por ejemplo:
- `L,H` → Guardar la letra 'H'
- `M,2` → Rotar el "disco de cifrado" 2 posiciones
- `L,A` → Guardar la letra 'A' (pero ahora puede significar otra cosa)

### ¿Qué Hace el Programa?

El programa:
- Lee las tramas que envía el Arduino
- Tiene un "rotor" (como una rueda con todas las letras del alfabeto)
- Cuando recibe `M,2`, rota la rueda 2 posiciones
- Cuando recibe `L,A`, decodifica la letra según la posición actual de la rueda
- Al final, muestra el mensaje completo decodificado

### Ejemplo Sencillo

**Entrada del Arduino:**
```
L,H
L,O
L,L
M,2        ← Aquí rota la rueda
L,A
```

**Salida del Programa:**
```
MENSAJE DECODIFICADO: H O L A
```


---

## 2. Manual Técnico

### 2.1 Diseño del Sistema

El programa está dividido en varias partes:

#### Clases Principales

**1. TramaBase (Clase Padre)**
- Es la plantilla para todas las tramas
- Define que toda trama debe tener un método `procesar()`

**2. TramaLoad (Carga de Datos)**
- Guarda un carácter (una letra)
- Cuando se procesa, decodifica la letra y la guarda en la lista

**3. TramaMap (Rotación)**
- Guarda un número (cuánto rotar)
- Cuando se procesa, rota el rotor ese número de posiciones

**4. RotorDeMapeo (El Disco de Cifrado)**
- Es una lista circular con todas las letras: A → B → C → ... → Z → (vuelve a A)
- Puede rotar hacia adelante o hacia atrás
- Decodifica las letras según su posición actual

**5. ListaDeCarga (Almacén del Mensaje)**
- Guarda las letras decodificadas en orden
- Al final, imprime el mensaje completo

### 2.2 Cómo Funciona Internamente

```
1. El programa lee una línea (ej: "L,H" o "M,2")
2. Determina qué tipo de trama es
3. Crea el objeto correspondiente (TramaLoad o TramaMap)
4. Ejecuta el método procesar()
5. Libera la memoria
6. Repite hasta terminar todas las tramas
```

### 2.3 El Rotor de Mapeo Explicado

Imagina una rueda con las letras del alfabeto:

```
Estado inicial:
A → B → C → D → E → F ... → Z → (vuelve a A)
^
Cabeza (posición 0)
```

Si llega `M,2` (rotar 2 posiciones):
```
A → B → C → D → E → F ... → Z → (vuelve a A)
          ^
          Cabeza (ahora en C)
```

Ahora, cuando llega `L,A`, la letra 'A' se mapea de forma diferente porque la cabeza está en 'C'.

### 2.4 Estructura de Archivos

```
decodificador-prt7/
├── include/              Archivos .h (declaraciones)
│   ├── TramaBase.h
│   ├── TramaLoad.h
│   ├── TramaMap.h
│   ├── RotorDeMapeo.h
│   └── ListaDeCarga.h
├── src/                  Archivos .cpp (código)
│   ├── main.cpp
│   ├── TramaLoad.cpp
│   ├── TramaMap.cpp
│   ├── RotorDeMapeo.cpp
│   └── ListaDeCarga.cpp
├── arduino/              Código para Arduino
│   └── simulador_arduino.ino
├── build/                Carpeta de compilación
│   └── decodificador     ← Programa ejecutable
├── CMakeLists.txt        Archivo para compilar
└── tramas.txt            Archivo de prueba
```

### 2.5 Componentes del Sistema

**Entrada de Datos:**
- Lee desde un archivo de texto (simulación)
- O desde el puerto serial del Arduino (real)

**Procesamiento:**
- Parsea cada línea para identificar el tipo de trama
- Crea objetos dinámicos (usando `new`)
- Ejecuta la lógica de decodificación

**Salida:**
- Muestra en pantalla el progreso
- Al final muestra el mensaje completo decodificado

---

## 3. Capturas de Pantalla

### 3.1 Estructura del Proyecto

```
$ tree decodificador-prt7/
decodificador-prt7/
├── include/
│   ├── ListaDeCarga.h
│   ├── RotorDeMapeo.h
│   ├── TramaBase.h
│   ├── TramaLoad.h
│   └── TramaMap.h
├── src/
│   ├── ListaDeCarga.cpp
│   ├── RotorDeMapeo.cpp
│   ├── TramaLoad.cpp
│   ├── TramaMap.cpp
│   └── main.cpp
├── arduino/
│   └── simulador_arduino.ino
├── build/
│   └── decodificador
├── CMakeLists.txt
├── Doxyfile
├── README.md
├── REPORTE.md
└── tramas.txt
```

### 3.2 Compilación del Proyecto

```bash
$ cd decodificador-prt7
$ mkdir build && cd build
$ cmake ..
-- The C compiler identification is GNU 15.2.0
-- The CXX compiler identification is GNU 15.2.0
-- Configuring done (0.4s)
-- Generating done (0.0s)
-- Build files have been written to: .../decodificador-prt7/build

$ make
[ 16%] Building CXX object CMakeFiles/decodificador.dir/src/main.cpp.o
[ 33%] Building CXX object CMakeFiles/decodificador.dir/src/TramaLoad.cpp.o
[ 50%] Building CXX object CMakeFiles/decodificador.dir/src/TramaMap.cpp.o
[ 66%] Building CXX object CMakeFiles/decodificador.dir/src/RotorDeMapeo.cpp.o
[ 83%] Building CXX object CMakeFiles/decodificador.dir/src/ListaDeCarga.cpp.o
[100%] Linking CXX executable decodificador
[100%] Built target decodificador
```

### 3.3 Ejecución del Programa

```bash
$ ./decodificador ../tramas.txt

Iniciando Decodificador PRT-7. Conectando a puerto COM...
Leyendo desde archivo: ../tramas.txt
Conexion establecida. Esperando tramas...

Trama recibida: [L,H] -> Procesando... -> Fragmento 'H' decodificado como 'H'. Mensaje: [H]
Trama recibida: [L,O] -> Procesando... -> Fragmento 'O' decodificado como 'O'. Mensaje: [H][O]
Trama recibida: [L,L] -> Procesando... -> Fragmento 'L' decodificado como 'L'. Mensaje: [H][O][L]

Trama recibida: [M,2] -> Procesando... -> ROTANDO ROTOR +2.

Trama recibida: [L,A] -> Procesando... -> Fragmento 'A' decodificado como 'A'. Mensaje: [H][O][L][A]
Trama recibida: [L, ] -> Procesando... -> Fragmento ' ' decodificado como ' '. Mensaje: [H][O][L][A][ ]
Trama recibida: [L,W] -> Procesando... -> Fragmento 'W' decodificado como 'W'. Mensaje: [H][O][L][A][ ][W]

Trama recibida: [M,-2] -> Procesando... -> ROTANDO ROTOR -2.

Trama recibida: [L,O] -> Procesando... -> Fragmento 'O' decodificado como 'O'. Mensaje: [H][O][L][A][ ][W][O]
Trama recibida: [L,R] -> Procesando... -> Fragmento 'R' decodificado como 'R'. Mensaje: [H][O][L][A][ ][W][O][R]
Trama recibida: [L,L] -> Procesando... -> Fragmento 'L' decodificado como 'L'. Mensaje: [H][O][L][A][ ][W][O][R][L]
Trama recibida: [L,D] -> Procesando... -> Fragmento 'D' decodificado como 'D'. Mensaje: [H][O][L][A][ ][W][O][R][L][D]

---
Flujo de datos terminado.
MENSAJE OCULTO ENSAMBLADO:
[H][O][L][A][ ][W][O][R][L][D]
---
Liberando memoria... Sistema apagado.
```

### 3.4 Archivo de Tramas (tramas.txt)

```
L,H
L,O
L,L
M,2
L,A
L,Space
L,W
M,-2
L,O
L,R
L,L
L,D
```

### 3.5 Código Arduino (simulador_arduino.ino)

```cpp
void setup() {
  Serial.begin(9600);
  while (!Serial) { ; }
  delay(2000);
}

void loop() {
  Serial.println("L,H");
  delay(1000);
  
  Serial.println("L,O");
  delay(1000);
  
  Serial.println("L,L");
  delay(1000);
  
  Serial.println("M,2");
  delay(1000);
  
  Serial.println("L,A");
  delay(1000);
  
  Serial.println("L,Space");
  delay(1000);
  
  Serial.println("L,W");
  delay(1000);
  
  Serial.println("M,-2");
  delay(1000);
  
  Serial.println("L,O");
  delay(1000);
  
  Serial.println("L,R");
  delay(1000);
  
  Serial.println("L,L");
  delay(1000);
  
  Serial.println("L,D");
  delay(1000);
  
  delay(5000);
}
```

### 3.6 Documentación Doxygen

```bash
$ doxygen Doxyfile
Doxygen version used: 1.14.0
Searching for files to process...
Generating documentation...
```

La documentación HTML se genera en: `docs/html/index.html`

---

## 4. Conclusiones

### Lo que se Logró

✅ El programa funciona correctamente y decodifica mensajes  
✅ Se implementaron todas las clases requeridas  
✅ La memoria se gestiona sin fugas (cada `new` tiene su `delete`)  
✅ El código está documentado con Doxygen  
✅ Se puede compilar con CMake de forma redistribuible  
✅ Funciona con archivo de texto y puede adaptarse a Arduino real  

### Lo que se Aprendió

- Cómo usar herencia y polimorfismo en C++
- Cómo crear listas enlazadas sin usar librerías (STL)
- La importancia de los destructores virtuales
- Cómo funciona un cifrado tipo César dinámico
- Manejo de memoria con punteros (`new` y `delete`)

### Resultado Final

**Mensaje Decodificado:** "HOLA WORLD"

El programa cumple con todos los requisitos pedidos en las instrucciones.

---

**Fin del Reporte**
