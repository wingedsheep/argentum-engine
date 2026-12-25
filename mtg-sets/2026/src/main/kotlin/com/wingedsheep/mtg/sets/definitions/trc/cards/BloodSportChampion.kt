package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BloodSportChampion = card("Blood-Sport Champion") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Klingon Warrior"
    power = 2
    toughness = 2
    oracleText = "Kicker {2} (You may pay an additional {2} as you cast this spell.)\n" +
        "Deathtouch\n" +
        "When this creature enters, if it was kicked, other creatures you control gain deathtouch until " +
        "end of turn."

    keywordAbility(KeywordAbility.kicker("{2}"))

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKicked
        effect = Patterns.Group.grantKeywordToAll(Keyword.DEATHTOUCH, GroupFilter.OtherCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Johann Bodin"
        flavorText = "\"Does anyone else wish their blood spilled?\""
        imageUri = "https://cards.scryfall.io/normal/front/6/6/660cee6d-a942-4595-b6cc-7c2053108944.jpg?1793196895"
        ruling("2026-10-07", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2026-10-07", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2026-10-07", "If you copy a kicked spell on the stack, the copy is also kicked.")
    }
}
