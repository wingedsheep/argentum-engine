package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MishraEminentOne = card("Mishra, Eminent One") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Artificer"
    power = 5
    toughness = 4
    oracleText = "At the beginning of combat on your turn, create a token that's a copy of target noncreature " +
        "artifact you control, except its name is Mishra's Warform and it's a 4/4 Construct artifact " +
        "creature in addition to its other types. It gains haste until end of turn. Sacrifice it at the " +
        "beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter(GameObjectFilter.Artifact.notCreature().youControl()))
        effect = Effects.CreateTokenCopyOfTarget(
            target = t,
            exceptions = CopyExceptions(
                nameOverride = "Mishra's Warform",
                addedCardTypes = setOf(CardType.CREATURE, CardType.ARTIFACT),
                addedSubtypes = setOf(Subtype.CONSTRUCT),
                powerOverride = 4, toughnessOverride = 4
            ),
            sacrificeAtStep = Step.END
        ) then Effects.ForEachInCollection(
            CollectionSlot.CreatedTokens, Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Randy Vargas"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f5b1daa-ec45-48de-9496-6ca5b491a0dc.jpg?1783919726"
        ruling("2022-10-14", "If the copied permanent is copying something else, then the token enters the battlefield as whatever that permanent copied (with the listed exceptions).")
        ruling("2022-10-14", "If the copied permanent has {X} in its mana cost, X is 0.")
        ruling("2022-10-14", "Any enters-the-battlefield abilities of the copied permanent will trigger when the token enters the battlefield. Any “as [this permanent] enters the battlefield” or “[this permanent] enters the battlefield with” abilities of the target permanent will also work.")
        ruling("2022-10-14", "Except for name, power, toughness, and types, the token copies exactly what was printed on the original permanent and nothing else (unless that permanent is copying something else or it is a token; see below). It doesn’t copy whether that permanent is tapped or untapped, whether it has any counters on it or Auras attached to it, and so on.")
        ruling("2022-10-14", "If the copied permanent is a token, the new token that’s created copies the original characteristics of that token as stated by the effect that created that token (with the listed exceptions).")
    }
}
