package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessDynamicStatic
import com.wingedsheep.sdk.scripting.effects.CopyExceptions

val ColossalCloneMaster = card("Colossal Clone Master") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Giant"
    power = 0
    toughness = 0
    oracleText = "Strange new worlds — You may have this creature enter as a copy of any creature on the " +
        "battlefield, except it isn't legendary and it has \"This creature's power and toughness are each " +
        "equal to the number of differently named lands you control.\""

    replacementEffect(
        EntersAsCopy(
            exceptions = CopyExceptions(
                removedSupertypes = setOf(Supertype.LEGENDARY),
                addedStaticAbilities = listOf(
                    SetBasePowerToughnessDynamicStatic(
                        DynamicAmounts.differentlyNamedLandsYouControl(),
                        DynamicAmounts.differentlyNamedLandsYouControl()
                    )
                )
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Joel Chaim Holtzman"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1eadfff4-1e89-4ff2-a91c-d45389b80d69.jpg?1793281192"
        ruling("2026-10-07", "To determine the number of differently named lands you control, count each land you control once, but only if its English name isn't exactly the same as another land you've already counted this way.")
        ruling("2026-10-07", "If the copied creature is copying something else, then Colossal Clone Master enters as a copy of whatever that permanent copied (with the listed exceptions).")
        ruling("2026-10-07", "Colossal Clone Master copies exactly what was printed on the original creature and nothing else, with the listed exceptions (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2026-10-07", "If the copied creature is a token, then Colossal Clone Master copies the original characteristics of that token as stated by the effect that created that token, with the listed exceptions.")
        ruling("2026-10-07", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2026-10-07", "Any \"When [this creature] enters\" abilities of the copied creature will trigger when Colossal Clone Master enters. Any \"As [this creature] enters\" or \"[This creature] enters with\" abilities of the chosen creature will also work.")
    }
}
