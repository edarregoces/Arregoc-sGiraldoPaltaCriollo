import ArbolSufijos._
import Oraculo._

package object ReconstCadenas{


    def reconstruirCadenaIngenuo(n:Int,o: Oraculo): Seq[Char]={
        val vacia = Seq(Nil)
        
        def sigmaN(k:Int): Seq[Seq[Char]]={
     
            if (k<=0) vacia
            else for(x <- alfabeto; y <- sigmaN(k-1)) yield x+: y
            
        } 

        (for(candidato <- sigmaN(n) if o(candidato)) yield candidato).headOption match{
            case None => throw IllegalArgumentException("Se ingreso un elemento fuera del alfabeto o una cadena vacua")
            case Some(candidato) => candidato
        }
            

    }
    

    def reconstruirCadenaMejorado(n:Int,o: Oraculo): Seq[Char]={
      val vacia = Seq(Nil)
      def sigmaN(k: Int): Seq[Seq[Char]]={
        if (k<=0) vacia
        else {
          for{
            y<-sigmaN(k-1)
            x<- alfabeto
            candidato = x+:y
            if o(candidato)
          } yield candidato
          
        }
        
      }

      

    }


    def reconstruirCadenaTurbo(n:Int,o: Oraculo): Seq[Char]={


    }


    def reconstruirCadenaTurboMejorada(n:Int,o: Oraculo): Seq[Char]={


    }


    def reconstruirCadenaTurboAcelerada(n:Int,o: Oraculo): Seq[Char]={


    }
}