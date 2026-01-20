package gui

import entity.*
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.visual.Visual
import java.lang.Exception

/**
 * TODO: anpassen an die Karten von Faraway - vllt zwei verschiedene ImageLoader für RegionCards und SanctuaryCards
*/


class CardImageLoader {

    private val cardPath = "cards"

    private val cardExtension = ".jpg"

    fun frontImage(card: Card): Visual {
        return try {
            val fileName = "${cardPath}/${card.id}${cardExtension}"

            if (card is RegionCard) {

                ImageVisual(path = fileName).apply {
                    style.borderRadius = BorderRadius.LARGE
                }
            } else {
                ImageVisual(path = fileName).apply {
                    style.borderRadius = BorderRadius.LARGE
                }

            }
        } catch (e: Exception) {
            when (card) {
                is RegionCard -> ColorVisual(255, 200, 0)
                is SanctuaryCard -> ColorVisual(255, 0, 0)
                else -> ColorVisual.RED
            }
        }
    }

    fun backImage(card: Card): Visual {
       return try {
            val backPath = "${cardPath}/back.jpg"

            if(card is RegionCard){
                ImageVisual(backPath)
            }else{
                ColorVisual.RED
            }
        }catch(e: Exception){
            ColorVisual.RED
        }
    }

}

