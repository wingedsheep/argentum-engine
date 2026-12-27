package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RankOfficer = card("Rank Officer") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Soldier"
    power = 3
    toughness = 1
    oracleText = "When this creature enters, you may discard a card. If you do, create a 2/2 black Zombie creature token.\n" +
        "{1}{B}, {T}, Exile a creature card from your graveyard: Each opponent loses 2 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(Effects.IfYouDo(Patterns.Hand.discardCards(1), Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            colors = setOf(Color.BLACK), creatureTypes = setOf("Zombie")
        )))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Tap, Costs.ExileFromGraveyard(1, GameObjectFilter.Creature))
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "102"
        artist = "Nicholas Gregory"
        flavorText = "It recruits the fresh and tosses the rotten."
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a05edf6-ade4-4052-924d-6057faa51693.jpg?1783933123"
        ruling("2019-06-14", "In a Two-Headed Giant game, Rank Officer’s last ability causes the opposing team to lose 4 life")
        ruling("2019-06-14", "While resolving Rank Officer’s triggered ability, you can’t discard multiple cards to create multiple Zombie tokens.")
    }
}
