package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WallOfStolenIdentity = card("Wall of Stolen Identity") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter Wall"
    power = 0
    toughness = 0
    oracleText = "You may have this creature enter as a copy of any creature on the battlefield, except it's a Wall " +
        "in addition to its other types and has defender. When you do, tap the copied creature and it " +
        "doesn't untap during its controller's untap step for as long as you control this creature."

    replacementEffect(
        EntersAsCopy(
            additionalSubtypes = listOf("Wall"),
            additionalKeywords = listOf(Keyword.DEFENDER),
            whenCopied = Effects.Tap(EffectTarget.TriggeringEntity) then Effects.GrantKeyword(
                AbilityFlag.DOESNT_UNTAP,
                EffectTarget.TriggeringEntity,
                Duration.WhileYouControlSource("this permanent"),
            ),
        ),
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/359cc32c-ba90-43e0-b584-09efd321a672.jpg?1783932811"
        ruling("2019-08-23", "If Wall of Stolen Identity copies a creature that’s normally not a creature (such as Mutavault), the copied permanent will be tapped and will remain tapped even when it’s no longer a creature for as long as you control Wall of Stolen Identity.")
        ruling("2019-08-23", "If the copied creature has {X} in its mana cost, X is considered to be 0.")
        ruling("2019-08-23", "Any enters-the-battlefield abilities of the copied creature will trigger when Wall of Stolen Identity enters the battlefield. Any “as [this creature] enters the battlefield” or “[this creature] enters the battlefield with” abilities of the chosen creature will also work.")
        ruling("2019-08-23", "If Wall of Stolen Identity somehow enters the battlefield at the same time as another creature, it can’t become a copy of that creature. You may choose only a creature that’s already on the battlefield.")
        ruling("2019-08-23", "If the chosen creature is a token, Wall of Stolen Identity copies the original characteristics of that token as stated by the effect that created the token. Wall of Stolen Identity doesn’t become a token in this case.")
        ruling("2019-08-23", "Once Wall of Stolen Identity has entered the battlefield and stolen a creature’s identity, players can take actions before the creature is tapped.")
        ruling("2019-08-23", "If Wall of Stolen Identity leaves the battlefield before its triggered ability has resolved, the copied creature will be tapped, but it will untap as normal.")
        ruling("2019-08-23", "Wall of Stolen Identity can copy a tapped creature. That creature just remains tapped and doesn’t untap during its controller’s next untap step for as long as you control Wall of Stolen Identity.")
        ruling("2019-08-23", "If another player gains control of Wall of Stolen Identity, its effect keeping the creature tapped expires. It won’t keep the creature from untapping anymore, even if you later regain control of Wall of Stolen Identity.")
        ruling("2019-08-23", "Wall of Stolen Identity copies exactly what was printed on the original creature (unless that creature is copying something else or is a token; see below). It doesn’t copy whether that creature is tapped or untapped, whether it has any counters on it or any Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
        ruling("2019-08-23", "If the chosen creature is copying something else (for example, if the chosen creature is another Wall of Stolen Identity), then Wall of Stolen Identity enters the battlefield as whatever the chosen creature copied.")
    }
}
