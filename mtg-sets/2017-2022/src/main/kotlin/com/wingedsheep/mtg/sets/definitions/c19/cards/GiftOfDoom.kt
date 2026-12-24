package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GiftOfDoom = card("Gift of Doom") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has deathtouch and indestructible.\n" +
        "Morph—Sacrifice another creature. (You may cast this card face down as a 2/2 creature for {3}. " +
        "Turn it face up any time for its morph cost.)\n" +
        "As this Aura is turned face up, you may attach it to a creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    morphCost = Costs.pay.SacrificeAnother(GameObjectFilter.Creature)
    morphFaceUpEffect = Effects.May(Effects.AttachToChosenHost(EffectTarget.Self))

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "James Zapata"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad6e1ba7-047b-41a3-8ab4-17a5c5476749.jpg?1783932809"
        ruling("2019-08-23", "This doesn't target the creature Gift of Doom will enchant, so an opponent's creature with hexproof or a creature with shroud may be chosen this way. The chosen recipient must be able to legally be enchanted by the Aura, so a creature with protection from black can't be chosen this way.")
        ruling("2019-08-23", "If there's no creature you can legally attach Gift of Doom to as you turn it face up, or if you choose not to attach it to a creature, it's put into its owner's graveyard.")
        ruling("2019-08-23", "You can't pay Gift of Doom's morph cost more than once.")
        ruling("2019-08-23", "No player may take any actions between the time you announce that you're turning Gift of Doom face up and the time it's attached to the chosen creature.")
    }
}
