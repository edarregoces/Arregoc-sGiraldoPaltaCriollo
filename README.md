# Arregoc-sGiraldoPaltaCriollo
Proyecto final PFYC Universidad del Valle 2026-2
Fundamentos de programacion funcional y concurrente
Escuela de Ingenieria de Sistemas y Computacion - Universidad del Valle
Autores: 

Evan David Arregocés Delgado - 2517690
Dilan Ivan Palta Reyes - 2610324
Cristian Camilo  Criollo Diaz - 2517199
Sara Giraldo Mosquera - 2417139

Entrega: 10 de diciembre de 2026
==============================================================================


1. DESCRIPCION DEL PROBLEMA
------------------------------------------------------------------------------
Existe una cadena secreta S sobre el alfabeto {a, c, g, t}. No se conoce S,
pero si su longitud n y un oraculo: una funcion Seq[Char] => Boolean que
responde si una cadena dada es subcadena de S. Cada consulta al oraculo
simula un experimento de laboratorio y es costosa (Thread.sleep).

Objetivo: reconstruir S haciendo las menos consultas posibles. Se implementan
cinco algoritmos, cada uno en version secuencial y en version paralela.

Propiedad clave: si una cadena w es subcadena de S, todos sus pedazos tambien
lo son. Esto permite descartar candidatas sin consultar el oraculo.


2. ESTRUCTURA DE ARCHIVOS
------------------------------------------------------------------------------
src/main/scala/
common/package.scala                (provisto) Utilidades de paralelismo:
task, parallel (2 y 4 tareas).
Oraculo/package.scala               (provisto) alfabeto, tipo Oraculo y
crearOraculo(delay)(secuencia).
ArbolSufijos/package.scala          Trie y arbol de sufijos.
ReconstCadenas/package.scala        Cinco algoritmos secuenciales.
ReconstCadenasPar/package.scala     Cinco algoritmos paralelos.
Readme.txt                          Version texto plano del readme por definicion en el enunciado
README.md                           Este archivo.
InformePRC.pdf                      Estructuras, correccion, tablas y uso de IA.

3. INSTRUCCIONES DE EJECUCION
------------------------------------------------------------------------------

3.1 Requisitos
- Java JDK 11 o superior.
- sbt 1.9 o superior.
- Conexion a internet la primera vez, para que sbt descargue Scala 3.3.4 y
  las dependencias de build.sbt (scala-parallel-collections, scalameter y
  munit).

3.2 Organizacion de los archivos
Los archivos subidos tienen nombres distintos a los de la seccion 2
(por ejemplo package_164ad1.scala). Antes de compilar, cada uno debe
quedar en su carpeta con el nombre package.scala:

  build.sbt
  Pruebas.sc
  src/main/scala/common/package.scala
  src/main/scala/Oraculo/package.scala
  src/main/scala/ArbolSufijos/package.scala
  src/main/scala/ReconstCadenas/package.scala
  src/main/scala/ReconstCadenasPar/package.scala

build.sbt y Pruebas.sc van en la raiz del proyecto.

3.3 Compilar
Desde la raiz del proyecto:

  sbt compile

El proyecto no tiene un metodo main, por eso "sbt run" no ejecuta las
funciones. Para probarlas use la consola de sbt (seccion 3.5) o el archivo
Pruebas.sc (seccion 3.8).

3.4 Crear el oraculo
Todas las funciones de reconstruccion reciben un oraculo, que se crea con:

  crearOraculo(delay)(cadena)

- delay: milisegundos que el oraculo espera en cada consulta.
- cadena: la cadena secreta S. Solo sirve para simular el experimento; los
  algoritmos no la conocen, solo reciben el oraculo y la longitud n.

3.5 Ejecutar las versiones secuenciales
Desde la raiz del proyecto abra la consola de sbt:

  sbt console

Luego escriba, linea por linea:

  import Oraculo._
  import ReconstCadenas._

  val o = crearOraculo(1)(Seq('a', 'c', 'c', 'a'))

  reconstruirCadenaIngenuo(4, o)
  reconstruirCadenaMejorado(4, o)
  reconstruirCadenaTurbo(4, o)
  reconstruirCadenaTurboMejorada(4, o)
  reconstruirCadenaTurboAcelerada(4, o)

Cada llamada devuelve la cadena secreta acca. Para salir de la consola
escriba :quit.

Las funciones reciben (n, o), donde n es la longitud de la cadena secreta.
Turbo, TurboMejorada y TurboAcelerada solo son correctas cuando n es
potencia de 2 (1, 2, 4, 8, 16, ...).

3.6 Ejecutar las versiones paralelas
En la misma consola importe el paquete paralelo. El umbral va como primer
parametro, en su propia lista de parametros:

  import ReconstCadenasPar._

  reconstruirCadenaIngenuoPar(2)(4, o)
  reconstruirCadenaMejoradaPar(2)(4, o)
  reconstruirCadenaTurboPar(2)(4, o)
  reconstruirCadenaTurboMejoradaPar(2)(4, o)
  reconstruirCadenaTurboAceleradaPar(2)(4, o)

Los nombres de las funciones paralelas terminan en Par, asi que no chocan
con las secuenciales y ambos paquetes pueden importarse juntos. Las versiones
paralelas devuelven la misma cadena que las secuenciales.

Umbral:
- Debe ser mayor o igual a 1. Con 0 la recursion no termina.
- Si el conjunto de candidatas tiene mas de umbral elementos, se parte en
  dos mitades que se procesan en tareas paralelas. Si tiene umbral
  elementos o menos, se procesa de forma secuencial.
- Con n pequeno, un umbral alto hace casi todo el trabajo de forma
  secuencial. Para observar el paralelismo use umbrales bajos o cadenas
  mas largas.

3.7 Funciones auxiliares
Filtros (ReconstCadenas, con sus versiones paralelas en ReconstCadenasPar):

  import ArbolSufijos._
  import ReconstCadenas._

  val sc2 = Seq(Seq('a', 'c'), Seq('c', 'c'), Seq('c', 'a'))
  filtrar(sc2, 2)
  filtrarAcelerado(sc2, 2)

Ambas funciones devuelven lo mismo. La concatenacion caac se descarta sin
consultar el oraculo, porque su ventana "aa" no esta en sc2. Las versiones
paralelas son filtrarPar(umbral)(sc2, 2) y
filtrarAceleradoPar(umbral)(sc2, 2), con import ReconstCadenasPar._.

Arbol de sufijos (ArbolSufijos):

  val t = arbolDeSufijos(Seq(Seq('a', 'c', 'a')))
  cabezas(t)                   // List(a, c)
  pertenece(Seq('c', 'a'), t)  // true: "ca" es sufijo de "aca"
  pertenece(Seq('a', 'c'), t)  // false: "ac" es prefijo, no sufijo
  pertenece(Seq('c'), t)       // false: "c" no es sufijo de "aca"

3.8 Ejecutar Pruebas.sc
Pruebas.sc prueba las versiones secuenciales con cadenas aleatorias y con
lotes de longitudes distintas. Se puede ejecutar de dos formas:
- Con VS Code y la extension Metals: abra Pruebas.sc y Metals evalua el
  archivo; los resultados aparecen junto a cada linea.
- Sin VS Code: copie el contenido en la consola de sbt (seccion 3.5),
  empezando por los imports, y pegue por bloques.

Precauciones:
- Cada consulta al oraculo espera costoOraculo milisegundos (1 en el
  archivo), asi que los lotes tardan.
- El algoritmo Ingenuo es exponencial. Segun los comentarios de Pruebas.sc,
  con n = 13 ya es casi impractico y con n = 14 no fue posible.
- Las lineas con cadenas de longitud 1024, 2048 o 4096 pueden consumir mucho
  tiempo y memoria; ejecutelas por separado.
- Turbo, TurboMejorada y TurboAcelerada solo son correctas para longitudes
  potencia de 2 (ver seccion 3.5).

4. PAQUETE ArbolSufijos
------------------------------------------------------------------------------
Estructuras (inmutables):
abstract class Trie
case class Nodo(car: Char, marcada: Boolean, hijos: List[Trie])
case class Hoja(car: Char, marcada: Boolean)

Un trie es un arbol donde cada nodo guarda un caracter; la raiz representa la
cadena vacia (Nodo(' ', false, ...)). Un nodo "marcado" indica que ahi termina
una cadena del conjunto. Un nodo intermedio puede estar marcado.

raiz(t), cabezas(t)
Funciones dadas: caracter de la raiz y caracteres de los hijos.

pertenece(s, t): Boolean
Recorre el trie siguiendo los caracteres de s. Devuelve true solo si existe
el camino completo Y el ultimo nodo esta marcado. Devuelve false en tres
casos: (a) no hay camino, (b) el camino existe pero el nodo final no esta
marcado (es prefijo o subcadena, no cadena), (c) quedan caracteres pero se
llego a una Hoja. Recursiva y con reconocimiento de patrones.

adicionar(s, t): Trie
Devuelve un NUEVO trie con s agregada (no muta el original). Casos:
- s vacia: marca el nodo actual (Nodo o Hoja).
- s con caracteres y el nodo es Nodo: si hay un hijo con ese caracter,
  se adiciona el resto de s en ese hijo (map sobre los hijos, conservando
  el orden); si no, se agrega un hijo nuevo.
- s con caracteres y el nodo es Hoja: la Hoja se convierte en Nodo (porque
  ahora tiene hijos) conservando su marca.
  Correccion por induccion sobre la longitud de s.

arbolDeSufijos(ss): Trie
Recibe una secuencia de secuencias y devuelve el trie con TODOS los sufijos
de cada una. Con flatMap genera los sufijos (drop(0), drop(1), ...) y con
foldLeft los inserta con adicionar a partir de un trie vacio.
Ejemplo: para {ACAC, CACT} contiene ACAC, CAC, AC, C, CACT, ACT, CT, T.
Observacion: guarda sufijos, pero cuando se consulta una cadena de la misma
longitud que las del conjunto original, preguntar por ella equivale a
preguntar si pertenece al conjunto.


5. PAQUETE ReconstCadenas (versiones secuenciales)
------------------------------------------------------------------------------
reconstruirCadenaIngenuo(n, o)
Genera las 4^n cadenas de longitud n (sigmaN, recursiva) y devuelve la
primera que el oraculo acepta. Es exponencial: solo practico con n pequeno.
Nota: el for ... headOption consulta el oraculo con todas las candidatas.

reconstruirCadenaMejorado(n, o)
Construye la cadena letra por letra. Parte de {lambda} y, en cada nivel k,
extiende cada cadena del nivel anterior con cada letra del alfabeto y se
queda solo con las que el oraculo acepta. Usa la propiedad de que los
prefijos de una subcadena tambien son subcadenas. Recursion sobre k.

reconstruirCadenaTurbo(n, o)       (n potencia de 2)
En vez de crecer de a una letra, duplica la longitud: SC_k se forma
concatenando cada cadena de SC_(k/2) con cada otra y filtrando con el
oraculo. Caso base k = 1: letras del alfabeto aceptadas por el oraculo.
Hace log2(n) niveles.

filtrar(SC, k)
Recibe cadenas de longitud k y devuelve las concatenaciones s1 ++ s2 cuyas
ventanas de longitud k (sliding(k)) estan todas en SC. Descarta, sin
consultar el oraculo, candidatas como CAAC cuando AA no esta en SC.
La pertenencia se pregunta sobre una lista (lineal en el tamano de SC).

reconstruirCadenaTurboMejorada(n, o)   (n potencia de 2)
Igual que Turbo, pero cada nivel usa filtrar(SC_(k/2), k/2) y solo consulta
al oraculo las candidatas que sobreviven al filtro. Menos consultas.

filtrarAcelerado(SC, k)
Igual que filtrar, pero guarda SC en un arbol de sufijos (arbolDeSufijos,
construido una sola vez) y pregunta con pertenece, que es proporcional a la
longitud de la cadena y no al tamano de SC.

reconstruirCadenaTurboAcelerada(n, o)  (n potencia de 2)
Igual que TurboMejorada, pero usando filtrarAcelerado (arbol de sufijos).

Argumento de correccion (para el informe): por induccion sobre k, el conjunto
de candidatas del nivel k contiene exactamente las subcadenas de S de longitud
k. Si w pertenece a S, sus pedazos tambien, asi que w se genera y el oraculo
(perfecto) descarta lo demas. En el nivel n solo queda S.


6. PAQUETE ReconstCadenasPar (versiones paralelas)
------------------------------------------------------------------------------
Todas reciben un parametro adicional, umbral, asociado al tamano del conjunto
de candidatas que se esta procesando:
- Si el conjunto tiene mas de umbral elementos, se parte en dos mitades
  (splitAt), cada mitad se procesa con parallel (paralelismo de tareas,
  paquete common) y los resultados se combinan.
- Si tiene umbral elementos o menos, se procesa de forma secuencial, porque
  crear tareas cuesta mas de lo que se ahorra con trabajo pequeno.
  Precondicion de todas: umbral >= 1 (con 0 y un conjunto de un elemento la
  recursion no termina). Los niveles k siguen siendo secuenciales (cada nivel
  necesita el anterior); el paralelismo ocurre DENTRO de cada nivel.

reconstruirCadenaIngenuoPar(umbral)(n, o)
Genera las 4^n candidatas (sigmaN, en un Vector) y la funcion interna
paralelizar busca en ellas. Si hay mas de umbral candidatas, parte en dos,
busca en cada mitad con parallel y combina con orElse (Option). Si no, usa
el for ... headOption sobre el trozo. Como solo S cumple el oraculo entre las
cadenas de longitud n, el resultado es el mismo que el secuencial.
Limitacion: no hay cancelacion; la otra mitad se evalua completa aunque una
ya haya encontrado la respuesta.

reconstruirCadenaMejoradoPar(umbral)(n, o)
La funcion extender(sc) convierte las cadenas de longitud k-1 en las de
longitud k. Si sc supera el umbral, la parte en mitades, las procesa con
parallel y concatena con ++. Si no, usa el for secuencial de Mejorado sobre
ese trozo. candidatas(k) recorre los niveles de forma secuencial.

reconstruirCadenaTurboPar(umbral)(n, o)   (n potencia de 2)
combinar(xs, previo) pega cada x de xs con TODAS las y de previo (= SC_(k/2),
calculado una sola vez). Solo se parte xs; previo permanece completo para
que se cubran todos los pares (x, y). Cada nivel hace |SC|^2 consultas
independientes, por lo que hay mas trabajo que repartir que en Mejorado.

filtrarPar(umbral)(SC, k)
Version paralela de filtrar: parte el primer generador (s1) y mantiene SC
completo en el segundo y en la pertenencia. Equivale a filtrar.

reconstruirCadenaTurboMejoradaPar(umbral)(n, o)   (n potencia de 2)
Como TurboMejorada, usando filtrarPar. El paralelismo esta en el filtro, que
es la parte costosa en CPU; el oraculo solo se consulta con los
sobrevivientes.

filtrarAceleradoPar(umbral)(SC, k)
Version paralela de filtrarAcelerado. El arbol de sufijos se construye una
sola vez (parte secuencial) y se comparte entre las tareas. Es seguro porque
el Trie es inmutable y pertenece solo lee.

reconstruirCadenaTurboAceleradaPar(umbral)(n, o)  (n potencia de 2)
Como TurboAcelerada, usando filtrarAceleradoPar.

Tecnica de paralelizacion utilizada: paralelismo de TAREAS con parallel del
paquete common (ForkJoinPool). Se puede complementar con paralelismo de DATOS
(colecciones paralelas, .par, importando CollectionConverters._); indicar en
el informe cual se uso en cada funcion.
