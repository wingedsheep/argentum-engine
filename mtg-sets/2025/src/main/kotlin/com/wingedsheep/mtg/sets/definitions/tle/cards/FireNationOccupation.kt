package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.firebendingAttackTrigger
import com.wingedsheep.sdk.model.Rarity

val FireNationOccupation = card("Fire Nation Occupation") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, create a 2/2 red Soldier creature token with firebending 1. " +
        "(Whenever it attacks, add {R}. This mana lasts until end of combat.)\n" +
        "Whenever you cast a spell during an opponent's turn, create a 2/2 red Soldier creature token with " +
        "firebending 1."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            2,
            2,
            setOf(Color.RED),
            setOf("Soldier"),
            keywords = setOf(Keyword.FIREBENDING),
            imageUri = "https://cards.scryfall.io/normal/front/2/d/2de43b03-9ac5-4292-ab29-2dc6210ef3d9.jpg?1777982247",
            triggeredAbilities = listOf(firebendingAttackTrigger(1))
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts()
        triggerRestriction = Conditions.IsOpponentsTurn
        effect = Effects.CreateToken(
            2,
            2,
            setOf(Color.RED),
            setOf("Soldier"),
            keywords = setOf(Keyword.FIREBENDING),
            imageUri = "https://cards.scryfall.io/normal/front/2/d/2de43b03-9ac5-4292-ab29-2dc6210ef3d9.jpg?1777982247",
            triggeredAbilities = listOf(firebendingAttackTrigger(1))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "105"
        artist = "Arthur Yuan"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/3455d55e-aef5-4eb1-bcd9-1ff9d1ab3698.jpg?1783904825"
        ruling("2025-10-02", "Multiple instances of firebending on the same creature trigger separately, each granting you the appropriate amount of mana.")
        ruling("2025-10-02", "Mana from firebending abilities isn't lost until you leave combat and go to your second main phase. It can be used at any time during combat, even after combat damage has been dealt.")
        ruling("2025-10-02", "Firebending abilities aren't mana abilities. They use the stack and can be responded to.")
        ruling("2025-10-02", "Any other mana you add during combat will still be lost as normal when moving between steps of combat.")
        ruling("2025-10-02", "\"Firebending N\" is a keyword that represents the ability \"Whenever this creature attacks, add N {R}. Until end of combat, you don't lose this mana as steps end.\"")
    }
}
