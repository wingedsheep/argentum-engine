package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EchoStorm = card("Echo Storm") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "When you cast this spell, copy it for each time you've cast your commander from the command zone " +
        "this game. You may choose new targets for the copies.\n" +
        "Create a token that's a copy of target artifact."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CopyTargetSpell(
            target = EffectTarget.TriggeringEntity,
            copies = DynamicAmounts.commanderCastCount(),
            mayChooseNewTargets = true,
        )
    }

    spell {
        val t = target(TargetFilter.Artifact)
        effect = Effects.CreateTokenCopyOfTarget(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Mark Poole"
        flavorText = "An organized and methodical reproduction."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/546da0df-db26-4f50-8b5e-eb09782dd1d1.jpg?1783934343"
        ruling("2018-07-13", "If the copied artifact is copying something else (for example, if the copied artifact is a Sculpting Steel), then the token enters the battlefield as whatever that artifact copied.")
        ruling("2018-07-13", "The token copies exactly what was printed on the original artifact and nothing else (unless that artifact is copying something else or is a token; see below). It doesn't copy whether that artifact is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its types, color, or so on.")
        ruling("2018-07-13", "Each Storm's triggered ability can copy the Storm spell even if that spell is countered before that ability resolves.")
        ruling("2018-07-13", "The copies are created on the stack, so they're not “cast.” Abilities that trigger when a player casts a spell (such as the Storm's ability itself) won't trigger.")
        ruling("2018-07-13", "If the copied artifact is a token, the token that's created copies the original characteristics of that token as stated by the effect that created the token.")
        ruling("2018-07-13", "Each copy resolves one at a time. Any abilities that trigger on the artifact token entering the battlefield resolve before the next copy resolves. The original spell is the last to resolve.")
        ruling("2018-07-13", "If the copied artifact has {X} in its mana cost, X is considered to be 0.")
        ruling("2018-07-13", "Each Storm's triggered ability counts only how many times you've cast your commander from the command zone before that triggered ability resolves. If you cast your commander again later, you won't get another copy.")
        ruling("2018-07-13", "Any enters-the-battlefield abilities of the copied artifact will trigger when the token enters the battlefield. Any “as [this artifact] enters the battlefield” or “[this artifact] enters the battlefield with” abilities of the chosen artifact will also work.")
        ruling("2018-07-13", "If your commander was countered, that time you cast it still counts.")
        ruling("2018-10-05", "If you have multiple commanders, you'll copy this spell for each time you've cast either of them. For example, if you've cast one commander once and one twice, you'll copy this spell three times.")
    }
}
