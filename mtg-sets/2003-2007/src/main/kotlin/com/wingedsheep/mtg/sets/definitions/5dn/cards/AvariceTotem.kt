package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AvariceTotem = card("Avarice Totem") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{5}: Exchange control of this artifact and target nonland permanent."

    activatedAbility {
        cost = Costs.Mana("{5}")
        val t = target(TargetFilter.NonlandPermanent)
        effect = Effects.ExchangeControl(EffectTarget.Self, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "104"
        artist = "Ben Thompson"
        flavorText = "Souls and steel, the essence of Mirrodin. Memnarch lacks one but has an abundance of the other."
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53a5cfa8-4091-445c-8641-64402cca7d2d.jpg?1783944385"
        ruling("2004-12-01", "It is possible to activate this ability in response to itself and generate some odd combinations. For example, if you control this card and another permanent, you can use this card’s ability and target the permanent you control. You can then use this card’s ability again and target a permanent your opponent controls. The second usage resolves first and you get your opponent’s permanent in exchange for this one. The first usage then resolves and swaps your other permanent for the Totem so you get it back. The net effect is that you can swap any non-land permanent you have for any of theirs if you can activate this ability twice. Note that your opponent does get the chance to use the Totem in between the resolutions of your two usages if they have the mana.")
    }
}
