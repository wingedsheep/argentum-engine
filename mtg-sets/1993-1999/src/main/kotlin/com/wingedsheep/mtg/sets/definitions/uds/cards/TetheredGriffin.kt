package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TetheredGriffin = card("Tethered Griffin") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Griffin"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "When you control no enchantments, sacrifice this creature."

    keywords(Keyword.FLYING)

    stateTriggeredAbility {
        condition = Conditions.YouControl(GameObjectFilter.Enchantment, negate = true)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Matthew D. Wilson"
        flavorText = "Poorly trained griffins sometimes attack the noble audiences that gather to watch their progress."
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bed19fa-e497-48de-8459-030e60fdc9a8.jpg?1783946081"
        ruling("2004-10-04", "The ability will trigger if you don’t control an enchantment, even for a brief moment during the resolution of another spell or ability.")
        ruling("2004-10-04", "Only checks if you control no enchantments at the time it triggers. It does not check again on resolution. Gaining control of an enchantment before then will not save the Griffin.")
    }
}
