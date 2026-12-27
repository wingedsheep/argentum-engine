package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HaazdaExonerator = card("Haazda Exonerator") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "{T}, Sacrifice this creature: Destroy target Aura."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val aura = target(TargetFilter.Enchantment.withSubtype(Subtype.AURA))
        effect = Effects.Destroy(aura)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "11"
        artist = "Kev Walker"
        flavorText = "\"This aura threatens the sanctity of your soul. Wrenching it free won't be easy on either of us. If you're ready, we'll begin.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87ca97f2-cf38-4d68-80a9-f4e890271e5c.jpg?1783943446"
    }
}
