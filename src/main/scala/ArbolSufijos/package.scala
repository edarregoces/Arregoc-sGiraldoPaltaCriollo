package object ArbolSufijos {

abstract class Trie 

case class Nodo(car:Char, marcada: Boolean, hijos:List[Trie]) extends Trie
case class Hoja(car:Char, marcada: Boolean) extends Trie

def raiz(t: Trie): Char = {
    t match{
        case Nodo(c,_,_) => c
        case Hoja(c,_) => c
    }
}

def cabezas(t:Trie):Seq[Char] = {
    t match{
        case Nodo(_,_,lt) => lt.map(t=>raiz(t))
        case Hoja(c,_) => Seq[Char](c)
    }
}

def pertenece(s: Seq[Char], t: Trie): Boolean = {
    s match{
        case Seq() =>
            t match {
                case Nodo(_, m, _) => m
                case Hoja(_, m) => m
            }
        case c +: resto => 
            t match {
                case Nodo(_, _, hijos) => hijos.find(h => raiz(h) == c) match {
                    case Some(hijo) => pertenece(resto,hijo)
                    case None => false
                }
                case Hoja(_, _) => false
            } 
    } 
}

def adicionar(s: Seq[Char], t: Trie): Trie = {
    s match {
        case Seq() =>
            t match {
                case Nodo(c, _, hijos) => Nodo(c, true, hijos)
                case Hoja(c, _) => Hoja(c, true)
            }

        case letra +: resto =>
            t match {
                case Nodo(c, m, hijos) =>
                    hijos.find(h => raiz(h) == letra) match {
                        case Some(hijo) => Nodo(c, m, hijos.map(h => if (raiz(h) == letra) adicionar(resto, h) else h))
                        case None => Nodo(c, m, hijos :+ adicionar(resto, Hoja(letra, false)))
                    }
                case Hoja(c, m) => Nodo(c, m, List(adicionar(resto, Hoja(letra, false))))
            }
    }

}


        
def arbolDeSufijos(ss: Seq[Seq[Char]]): Trie = {
    val vacio: Trie = Nodo(' ', false, Nil)
    // val sufijos = ss.flatMap(chain => (0 until chain.length).map(i => chain.drop(i)))
    val sufijos = for (chain <- ss; i <-(0 until chain.length)) yield chain.drop(i)
    sufijos.foldLeft[Trie](vacio) { (t, cola) => adicionar(cola, t)

    }
    
}

        

}