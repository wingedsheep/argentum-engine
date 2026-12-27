package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DwarvenLightsmith = card("Dwarven Lightsmith") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dwarf Cleric"
    power = 3
    toughness = 4
    oracleText = "Assist (Another player can pay up to {5} of this spell's cost.)\n" +
        "When this creature enters, creatures your team controls get +1/+1 until end of turn."

    keywords(Keyword.ASSIST)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.yourTeamControls()),
            Effects.ModifyStats(1, 1, EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27"
        artist = "Craig J Spearing"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98689a75-aa88-4c83-8104-0352b829503e.jpg?1783934872"
        ruling("2018-06-08", "Dwarven Lightsmith’s ability affects only creatures your team controls at the time it resolves. Creatures that come under your team’s control later in the turn won’t get +1/+1.")
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana “as though it were mana of any color” or “of any type,” that player must still pay for the colored mana in that spell’s total cost. That cost doesn’t become generic.")
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell’s reminder text.")
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
        ruling("2018-06-08", "Only the generic mana portion of a spell’s cost can be paid with assist. Any colored mana costs must be paid by the spell’s controller, even if the assisting player paid mana of that color.")
    }
}
