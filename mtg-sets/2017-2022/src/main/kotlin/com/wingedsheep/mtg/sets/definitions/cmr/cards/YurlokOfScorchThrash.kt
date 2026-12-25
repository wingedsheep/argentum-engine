package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.LoseLifeForUnspentMana
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

val YurlokOfScorchThrash = card("Yurlok of Scorch Thrash") {
    manaCost = "{1}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Lizard Shaman"
    power = 4
    toughness = 4
    oracleText = "Vigilance\n" +
        "A player losing unspent mana causes that player to lose that much life.\n" +
        "{1}, {T}: Each player adds {B}{R}{G}."

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = LoseLifeForUnspentMana
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.AddMana(Color.BLACK) then
                Effects.AddMana(Color.RED) then
                Effects.AddMana(Color.GREEN),
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "293"
        artist = "Jesper Ejsing"
        flavorText = "The gifts of Jund never come without a price."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ead8a1f5-6260-47fa-a649-43711ec5bbeb.jpg?1783928767"
        ruling("2020-11-10", "Yurlok's middle ability is similar to the \"mana burn\" rule from years past. The loss of life happens at the same time the mana is lost. This loss of life doesn't use the stack and can't be responded to.")
        ruling("2020-11-10", "Multiple Yurloks on the battlefield won't cause additional life loss. For example, if two players each control a Yurlok and a player still has three unspent mana as a step or phase ends, that player will lose only 3 life.")
    }
}
