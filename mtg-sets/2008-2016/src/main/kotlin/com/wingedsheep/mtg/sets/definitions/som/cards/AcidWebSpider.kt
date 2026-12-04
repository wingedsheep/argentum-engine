package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Acid Web Spider
 * {3}{G}{G}
 * Creature — Spider
 * 3/5
 *
 * Reach
 * When this creature enters, you may destroy target Equipment.
 *
 * The target is chosen when the trigger goes on the stack; [Effects.May] asks whether to destroy
 * it on resolution (same shape as Hammer of Ruin).
 */
val AcidWebSpider = card("Acid Web Spider") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spider"
    power = 3
    toughness = 5
    oracleText = "Reach\nWhen this creature enters, you may destroy target Equipment."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT)))
        effect = Effects.May(Effects.Destroy(t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Austin Hsu"
        flavorText = "Its web is an excellent source of found copper for the daring or the stupid."
        imageUri = "https://cards.scryfall.io/normal/front/9/6/968a25a5-9ec1-47fa-bf1f-e65eb75fdb00.jpg?1783941720"
    }
}
