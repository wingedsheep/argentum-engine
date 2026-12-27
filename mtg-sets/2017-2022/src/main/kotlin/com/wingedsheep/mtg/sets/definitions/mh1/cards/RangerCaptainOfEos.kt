package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RangerCaptainOfEos = card("Ranger-Captain of Eos") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier Ranger"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, you may search your library for a creature card with mana value 1 or less, reveal it, put it into your hand, then shuffle.\n" +
        "Sacrifice this creature: Your opponents can't cast noncreature spells this turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        effect = Patterns.Library.searchLibrary(GameObjectFilter.Creature.manaValueAtMost(1), reveal = true)
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.CantCastSpells(EffectTarget.Controller, spellFilter = GameObjectFilter.Noncreature)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "21"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af3928b4-813a-4120-8799-de34235d60ac.jpg?1783933158"
        ruling("2019-06-14", "Your opponents may cast spells in response to the last ability of Ranger-Captain of Eos. The ability won’t affect those spells and it won’t affect spells that those players cast before you activated it. (In other words, the ability can’t be used to counter a spell.)")
        ruling("2019-06-14", "If a card in a player’s library has {X} in its mana cost, X is considered to be 0.")
    }
}
