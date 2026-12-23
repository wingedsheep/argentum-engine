package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MassDiminish = card("Mass Diminish") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Until your next turn, creatures target player controls have base power and toughness 1/1.\n" +
        "Flashback {3}{U} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    keywordAbility(KeywordAbility.flashback("{3}{U}"))

    spell {
        val t = target(Targets.Player)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.targetPlayerControls(t)),
            Effects.SetBasePowerAndToughness(1, 1, EffectTarget.IterationEntity, Duration.UntilYourNextTurn),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "E. M. Gist"
        flavorText = "Transformed from brute to cute."
        imageUri = "https://cards.scryfall.io/normal/front/7/6/762a0e40-af3c-4ef9-a9fc-0414a1758385.jpg?1783932812"
        ruling("2019-08-23", "Effects that raise or lower a creature's power and/or toughness, such as the effect of Titanic Growth, will apply to that creature no matter when they started to take effect. The same is true for any counters that change its power and/or toughness.")
        ruling("2019-08-23", "In a multiplayer game, if you leave the game after Mass Diminish resolves but before your next turn begins, its effect lasts until your next turn would have begun. It neither expires immediately nor lasts indefinitely.")
        ruling("2019-08-23", "Mass Diminish overwrites all previous effects that set a creature's base power and toughness to specific values. Any power- or toughness-setting effects that start to apply after that ability resolves will overwrite this effect.")
        ruling("2019-08-23", "Mass Diminish affects only creatures the target player controls at the time it resolves. Creatures they begin to control later before your next turn won't be 1/1.")
        ruling("2019-08-23", "Because damage remains marked on a creature until it's removed as the turn ends, nonlethal damage dealt to a creature the target player controls may become lethal once its base toughness becomes 1.")
        ruling("2019-08-23", "Mass Diminish targets the player, not their creatures. A creature with hexproof or protection from blue may be shrunk this way.")
        ruling("2021-03-19", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2021-03-19", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2021-03-19", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2021-03-19", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2021-03-19", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
        ruling("2021-03-19", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
    }
}
