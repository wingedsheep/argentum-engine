package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MockingDoppelganger = card("Mocking Doppelganger") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 0
    toughness = 0
    oracleText = "Flash\n" +
        "You may have this creature enter as a copy of a creature an opponent controls, except it has " +
        "\"Other creatures with the same name as this creature are goaded.\" (They attack each combat if " +
        "able and attack a player other than you if able.)"

    keywords(Keyword.FLASH)

    replacementEffect(
        EntersAsCopy(
            copyFilter = GameObjectFilter.Creature.opponentControls(),
            exceptions = CopyExceptions(addedStaticAbilities = listOf(Goaded(GroupFilter(GameObjectFilter.Creature.sharingNameWith(EffectTarget.Self), excludeSelf = true))))
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "617"
        artist = "Igor Grechanyi"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cb48ed1-6386-4f3f-8413-671b59eb7b96.jpg?1783922543"
        ruling("2022-06-10", "Except for the added ability, Mocking Doppelganger copies exactly what was printed on the original creature (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it, whether it has any Auras and/or Equipment attached to it, or any non-copy effects that changed its power, toughness, types, color, and so on.")
        ruling("2022-06-10", "If the chosen creature is a token, Mocking Doppelganger copies the original characteristics of that token, except for the added ability. Mocking Doppelganger doesn't become a token in this case.")
        ruling("2022-06-10", "Any enters-the-battlefield abilities of the copied creature will trigger when Mocking Doppelganger enters the battlefield. Any “as [this creature] enters the battlefield” or “[this creature] enters the battlefield with” abilities of the chosen creature will also work.")
        ruling("2022-06-10", "If the chosen creature has {X} in its mana cost, X is considered to be 0.")
        ruling("2022-06-10", "If the chosen creature is copying something else, Mocking Doppelganger will use the copiable values of the chosen creature. In most cases, it will be a copy of whatever the chosen creature is copying.")
        ruling("2022-06-10", "If Mocking Doppelganger somehow enters the battlefield at the same time as another creature an opponent controls, it can't become a copy of that creature. You may choose only a creature that's already on the battlefield.")
    }
}
