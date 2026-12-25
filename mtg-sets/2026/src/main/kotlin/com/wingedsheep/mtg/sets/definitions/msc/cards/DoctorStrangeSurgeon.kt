package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyLifeGain
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DoctorStrangeSurgeon = card("Doctor Strange, Surgeon") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Doctor Hero"
    power = 2
    toughness = 5
    oracleText = "Lifelink\n" +
        "If you would gain life, you gain twice that much life instead.\n" +
        "At the beginning of each combat, if you have at least 10 life more than your starting life total, " +
        "creatures you control get +2/+2 and gain vigilance until end of turn."

    keywords(Keyword.LIFELINK)

    replacementEffect(ModifyLifeGain(multiplier = 2))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.LifeAboveStartingBy(10)
        effect = Patterns.Group.modifyStatsForAll(2, 2, GroupFilter.AllCreaturesYouControl) then
            Patterns.Group.grantKeywordToAll(Keyword.VIGILANCE, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "591"
        artist = "Erikas Perl"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f872a2cd-e684-47be-885f-27a4666399fa.jpg?1783903085"
    }
}
