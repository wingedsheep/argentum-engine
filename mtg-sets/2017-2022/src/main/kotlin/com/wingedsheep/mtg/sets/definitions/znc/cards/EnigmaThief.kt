package com.wingedsheep.mtg.sets.definitions.znc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EnigmaThief = card("Enigma Thief") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sphinx Rogue"
    power = 5
    toughness = 5
    oracleText = "Prowl {3}{U} (You may cast this spell for its prowl cost if you dealt combat damage to a player " +
        "this turn with a Sphinx or Rogue.)\n" +
        "Flying\n" +
        "When this creature enters, for each opponent, return up to one target nonland permanent that " +
        "player controls to its owner's hand."

    keywordAbility(KeywordAbility.prowl("{3}{U}"))
    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(
            TargetFilter.NonlandPermanentOpponentControls,
            optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent),
            differentControllers = true
        )
        effect = Effects.ForEachTarget(Effects.ReturnToHand(EffectTarget.ContextTarget(0)))
        description = "When this creature enters, for each opponent, return up to one target nonland " +
            "permanent that player controls to its owner's hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Victor Adame Minguez"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/3536a97f-565b-45c6-a54b-96afd2a268ec.jpg?1783929495"
        ruling("2020-09-25", "If a nonland permanent changes control while it's the target of Enigma Thief's ability, that permanent won't be a legal target as the ability resolves. Any remaining legal targets will be returned to their owners' hand.")
        ruling("2020-09-25", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a prowl cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2020-09-25", "You can cast a spell for its prowl cost any time in a turn after a creature you control of a matching type has dealt combat damage to a player. It doesn't matter if that player left the game, if that creature left the battlefield or left your control, or if that creature no longer has a matching type.")
        ruling("2020-09-25", "Prowl compares the creature types of the spell with the creature types of the creatures that dealt combat damage to players this turn. Normally this means that you can cast Enigma Thief for its prowl cost only if a Sphinx or Rogue dealt combat damage to a player, but if an effect causes the spell to have other creature types, the prowl ability is also satisfied by a creature with those additional types having dealt combat damage to a player.")
    }
}
