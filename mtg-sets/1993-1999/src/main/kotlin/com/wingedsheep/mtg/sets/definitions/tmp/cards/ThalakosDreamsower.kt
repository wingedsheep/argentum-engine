package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ThalakosDreamsower = card("Thalakos Dreamsower") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Thalakos Wizard"
    power = 1
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "You may choose not to untap this creature during your untap step.\n" +
        "Whenever this creature deals damage to an opponent, tap target creature. That creature doesn't " +
        "untap during its controller's untap step for as long as this creature remains tapped."

    keywords(Keyword.SHADOW)

    flags(AbilityFlag.MAY_NOT_UNTAP)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.Opponent)
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t) then
            Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, t, Duration.WhileSourceTapped("Thalakos Dreamsower"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "Susan Van Camp"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d725cdc0-3a85-4722-bb13-40c336f511b6.jpg?1783946650"
        ruling("2021-03-19", "Once a creature has been blocked, that creature remains blocked and will deal and be dealt combat damage even if it gains or loses shadow or if the blocking creature gains or loses shadow.")
        ruling("2021-03-19", "If an attacking creature has multiple evasion abilities, such as shadow and flying, a creature can block it only if that creature satisfies all of the appropriate evasion abilities.")
        ruling("2021-03-19", "Multiple instances of shadow on the same creature are redundant.")
        ruling("2004-10-04", "Can be used on a creature that is already tapped.")
    }
}
