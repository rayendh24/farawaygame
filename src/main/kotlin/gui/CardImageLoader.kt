package gui

import entity.*
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.visual.Visual

//TODO: anpassen an die Karten von Faraway - vllt zwei verschiedene ImageLoader für RegionCards und SanctuaryCards



/**
 * This class handles loading the images of [RegionCard]s and [SanctuaryCard]s
 */
class CardImageLoader {

    private val cardPath = "cards"

    private val cardExtension = ".jpg"

    /**
     * Searches a card through its id and puts the [Visual] as 
     * the front image of it
     * @returns ImageVisual
     * @throws IllegalArgumentException
     */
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
        } catch (e: IllegalArgumentException) {
            println("Failed to load card image: ${e.message}")
            when (card) {
                is RegionCard -> ColorVisual(255, 200, 0)
                is SanctuaryCard -> ColorVisual(255, 0, 0)
                else -> ColorVisual.RED
            }
        }
    }

    /**
     * Searches a card through its id and puts the [Visual] as 
     * the back image of it
     * @returns ImageVisual
     * @throws IllegalArgumentException
     */
    fun backImage(card: Card): Visual {
       return try {
            val backPath = "${cardPath}/back.jpg"

            if(card is RegionCard){
                ImageVisual(backPath)
            }else{
                ColorVisual.RED
            }
        }catch(e: IllegalArgumentException){
            println("Failed to load back image: ${e.message}")
            ColorVisual.RED
        }
    }

}

