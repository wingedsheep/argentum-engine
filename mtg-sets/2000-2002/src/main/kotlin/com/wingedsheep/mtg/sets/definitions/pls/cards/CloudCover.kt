package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CloudCover = card("Cloud Cover") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment"
    oracleText = "Whenever another permanent you control becomes the target of a spell or ability an opponent " +
        "controls, you may return that permanent to its owner's hand."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.youControl()).becomesTarget(byOpponent = true)
        effect = Effects.May(Effects.ReturnToHand(EffectTarget.TriggeringEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Marc Fishman"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/943b3886-5556-474f-8dc1-18219e25abc3.jpg?1783945609"
    }
}
