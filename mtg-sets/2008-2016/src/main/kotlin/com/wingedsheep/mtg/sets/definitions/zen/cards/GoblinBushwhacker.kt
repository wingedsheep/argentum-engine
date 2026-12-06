package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Goblin Bushwhacker
 * {R}
 * Creature — Goblin Warrior
 * 1/1
 *
 * Kicker {R} (You may pay an additional {R} as you cast this spell.)
 * When this creature enters, if it was kicked, creatures you control get +1/+0 and gain haste until end of turn.
 *
 * The kicked check is an intervening "if" ([WasKicked]); the group is locked in on resolution,
 * so creatures that arrive later in the turn get neither bonus.
 */
val GoblinBushwhacker = card("Goblin Bushwhacker") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 1
    toughness = 1
    oracleText = "Kicker {R} (You may pay an additional {R} as you cast this spell.)\n" +
        "When this creature enters, if it was kicked, creatures you control get +1/+0 and gain haste until end of turn."

    keywordAbility(KeywordAbility.kicker("{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = WasKicked
        effect = Patterns.Group.pumpAndGrantToAll(1, 0, Keyword.HASTE, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/4085a5bf-a71b-4c73-9b39-0dcc328fe11b.jpg?1783942145"
    }
}
