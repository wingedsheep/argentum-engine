package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MuddleTheEverChanging = card("Muddle, the Ever-Changing") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Elemental Otter Shapeshifter"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast an instant or sorcery spell, Muddle becomes a copy of up to one target " +
        "nonlegendary creature you control until end of turn, except it has myriad. (Whenever it attacks, " +
        "for each opponent other than defending player, you may create a token copy that's tapped and " +
        "attacking that player or a planeswalker they control. Exile the tokens at end of combat.)"

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        val t = target(TargetFilter(GameObjectFilter.Creature.youControl().nonlegendary()), optional = true)
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = t,
            affected = EffectTarget.Self,
            duration = Duration.EndOfTurn,
            exceptions = CopyExceptions(addedKeywords = setOf(Keyword.MYRIAD))
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/916d3e31-3243-47b3-b7d2-ce9a6dd47aba.jpg?1783903867"
        ruling("2026-03-20", "Any \"enters\" abilities of the copied creature will trigger when the tokens enter. Any \"as [this creature] enters\" or \"[this creature] enters with\" abilities of the copied creature will also work.")
        ruling("2026-03-20", "Each token copies exactly what was printed on the original creature and nothing else. It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2026-03-20", "While Muddle is a copy of something else, it won't have its own triggered ability. However, if Muddle still has abilities on the stack waiting to resolve, they will do so. (It won't get multiple instances of myriad this way.)")
        ruling("2026-03-20", "If the copied creature is a token, Muddle copies the original characteristics of that token as stated by the effect that created that token, with the stated exception.")
        ruling("2026-03-20", "If the defending player is your only opponent, no tokens are put onto the battlefield.")
        ruling("2026-03-20", "Muddle's ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack.")
        ruling("2026-03-20", "If an instance of myriad creates more than one token for any given player (due to an effect such as the one Doubling Season creates), you may choose separately for each token whether it's attacking the player or a planeswalker they control.")
        ruling("2026-03-20", "Although the tokens enter attacking, they were never declared as attackers. Abilities that trigger whenever a creature attacks won't trigger, including the myriad ability of the tokens. If there are any costs to have a creature attack, those costs won't apply to the tokens.")
        ruling("2026-03-20", "The tokens created by a single instance of myriad all enter at the same time.")
        ruling("2026-03-20", "If the target creature is an illegal target as Muddle's ability tries to resolve, it won't resolve and none of its effects will happen. Muddle won't have myriad.")
        ruling("2026-03-20", "If the copied creature is copying something else, then Muddle becomes a copy of whatever that creature copied, with the stated exception.")
        ruling("2026-03-20", "When Muddle becomes a copy of the target creature, it's neither entering nor leaving the battlefield. Any enters abilities or leaves-the-battlefield abilities won't trigger.")
        ruling("2026-03-20", "The term \"defending player\" in the myriad rules (or any other ability of an attacking creature) refers to the player the creature with myriad was attacking, the controller of the planeswalker it was attacking, or the protector of the battle it was attacking at the time the ability resolves. If that creature is no longer attacking, it refers to the appropriate player based on who or what the creature was last attacking.")
        ruling("2026-03-20", "You choose whether each token is attacking the player or a planeswalker they control as the token is created. If it's attacking a planeswalker, you choose which one. You can't have any of the tokens attack a battle.")
        ruling("2026-03-20", "Except for the listed exception, Muddle copies exactly what was printed on the target creature and nothing else (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
    }
}
