package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val SubjugateTheHobbits = card("Subjugate the Hobbits") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Gain control of each noncommander creature with mana value 3 or less."

    spell {
        effect = Patterns.Group.gainControlOfGroup(
            GroupFilter(GameObjectFilter.Creature.manaValueAtMost(3)
                .withStatePredicate(StatePredicate.Not(StatePredicate.IsCommander))),
            Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Chris Cold"
        flavorText = "\"This is worse than Mordor! Much worse, in a way. It comes home to you, as they say, because it is a home, and you remember it before it was all ruined.\"\n—Sam"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/6206d9f1-6a57-46a2-942f-6f20e33e5d6a.jpg?1783916032"
    }
}
