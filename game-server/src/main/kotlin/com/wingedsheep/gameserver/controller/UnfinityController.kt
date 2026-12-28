package com.wingedsheep.gameserver.controller

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.sdk.model.StickerSheets
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/** Card and printing choices for constructed supplementary decks. */
@RestController
class UnfinityController(private val registry: CardRegistry) {
    data class Face(val collectorNumber: String, val lights: List<Int>, val imageUri: String)
    data class Attraction(val name: String, val faces: List<Face>)
    data class Sheet(val number: Int, val name: String, val imageUri: String)
    data class Catalog(val attractions: List<Attraction>, val stickerSheets: List<Sheet>)

    @GetMapping("/api/unfinity")
    fun catalog(): Catalog = Catalog(
        attractions = registry.allCardNames().mapNotNull { name ->
            val card = registry.getCard(name) ?: return@mapNotNull null
            val faces = card.metadata.attractionFaces
            if (faces.isEmpty()) return@mapNotNull null
            Attraction(card.name, faces.toSortedMap().map { (number, face) ->
                Face(number, face.lights.sorted(), face.imageUri)
            })
        }.distinctBy { it.name }.sortedBy { it.name },
        stickerSheets = StickerSheets.all.values.sortedBy { it.number }.map { Sheet(it.number, it.name, it.imageUri) },
    )
}
