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
}