import common._
import scala.collection.parallel.CollectionConverters._
import Oraculo._
import ArbolSufijos._

package object ReconstCadenasPar {

  def reconstruirCadenaIngenuoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    val SC0: Seq[Seq[Char]] = Seq(Seq())

    def sigmaN(k: Int): Seq[Seq[Char]] = {
      if (k <= 0) SC0
      else for (x <- alfabeto; y <- sigmaN(k - 1)) yield x +: y

    }

    def paralelizar(cands: Seq[Seq[Char]]): Option[Seq[Char]] = {
      if (cands.length > umbral) {
        val (izq, der) = cands.splitAt(cands.length / 2)
        val (r1, r2) = parallel(paralelizar(izq), paralelizar(der))
        r1.orElse(r2)}
      else {
        (for (candidato <- cands if o(candidato)) yield candidato).headOption
      }
  }
    paralelizar(sigmaN(n).toVector).getOrElse(Seq())
}
  def reconstruirCadenaMejoradaPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    val SC0: Seq[Seq[Char]] = Seq(Seq())

    def extender(sc: Seq[Seq[Char]]): Seq[Seq[Char]] =
      if (sc.length > umbral) {
        val (izq, der) = sc.splitAt(sc.length / 2)
        val (r1, r2) = parallel(extender(izq), extender(der))
        r1 ++ r2 }
      else for(y <- sc ; x <- alfabeto; candidato = y :+ x if o(candidato)) yield candidato

    def candidatas(k: Int): Seq[Seq[Char]] =
      if (k <= 0) SC0
      else extender(candidatas(k - 1))

    candidatas(n).headOption.getOrElse(Seq())
  }

  def reconstruirCadenaTurboPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    val SC0: Seq[Seq[Char]] = Seq(Seq())


    def combinar(xs: Seq[Seq[Char]], previo: Seq[Seq[Char]]): Seq[Seq[Char]] =
      if (xs.length > umbral) {
        val (izq, der) = xs.splitAt(xs.length / 2)
        val (r1, r2)   = parallel(combinar(izq,previo), combinar(der,previo))
        r1 ++ r2
      } else {
        for(x <- xs; y <- previo; candidato = x ++ y if o(candidato)) yield candidato
      }


    def candidatas(k: Int): Seq[Seq[Char]] =
      if (k <= 0) SC0
      else if (k == 1) for (c <- alfabeto if o(Seq(c))) yield Seq(c)
      else {
        val previo = candidatas(k / 2)
        combinar(previo, previo)
      }

    candidatas(n).headOption.getOrElse(Seq())
  }

  def filtrarPar(umbral: Int)(SC: Seq[Seq[Char]], k: Int): Seq[Seq[Char]] = {
    def combinar(xs: Seq[Seq[Char]], previo: Seq[Seq[Char]]): Seq[Seq[Char]] =
      if (xs.length > umbral) {
        val (izq, der) = xs.splitAt(xs.length / 2)
        val (r1, r2) = parallel(combinar(izq, previo), combinar(der, previo))
        r1 ++ r2
      } else {
        for (s1 <- xs; s2 <- previo; s = s1 ++ s2 if s.sliding(k).forall(w => previo.contains(w))) yield s
      }

    val previo = SC.toVector
    combinar(previo, previo)
  }
  def reconstruirCadenaTurboMejoradaPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    val SC0: Seq[Seq[Char]] = Seq(Seq())

    def candidatas(k: Int): Seq[Seq[Char]] =
      if (k <= 0) SC0
      else if (k == 1) for (c <- alfabeto if o(Seq(c))) yield Seq(c)
      else {
        val previo = candidatas(k / 2)
        for (s <- filtrarPar(umbral)(previo, k / 2) if o(s)) yield s
      }

    candidatas(n).headOption.getOrElse(Seq())
  }

  def filtrarAceleradoPar(umbral: Int)(SC: Seq[Seq[Char]], k: Int): Seq[Seq[Char]] = {
    val arbol = arbolDeSufijos(SC)

    def combinar(xs: Seq[Seq[Char]], previo: Seq[Seq[Char]]): Seq[Seq[Char]] =
      if (xs.length > umbral) {
        val (izq, der) = xs.splitAt(xs.length / 2)
        val (r1, r2)   = parallel(combinar(izq, previo), combinar(der, previo))
        r1 ++ r2
      } else {
        for (s1 <- xs; s2 <- previo; s = s1 ++ s2 if s.sliding(k).forall(w => pertenece(w, arbol))) yield s
      }

    val previo = SC.toVector
    combinar(previo, previo)
  }

  def reconstruirCadenaTurboAceleradaPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    val SC0: Seq[Seq[Char]] = Seq(Seq())

    def candidatas(k: Int): Seq[Seq[Char]] =
      if (k <= 0) SC0
      else if (k == 1) for (c <- alfabeto if o(Seq(c))) yield Seq(c)
      else {
        val previo = candidatas(k / 2)
        for (s <- filtrarAceleradoPar(umbral)(previo, k / 2) if o(s)) yield s
      }

    candidatas(n).headOption.getOrElse(Seq())
  }
}
