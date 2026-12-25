package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.predicates.DamageRecipientKind
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WaveOfRats = card("Wave of Rats") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat"
    power = 4
    toughness = 2
    oracleText = "Trample\n" +
        "When this creature dies, if it dealt combat damage to a player this turn, return it to the " +
        "battlefield under its owner's control.\n" +
        "Blitz {4}{B} (If you cast this spell for its blitz cost, it gains haste and \"When this creature " +
        "dies, draw a card.\" Sacrifice it at the beginning of the next end step.)"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dies()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Creature.hasDealtDamageThisTurn(combatOnly = true, to = DamageRecipientKind.Player))
        effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    keywordAbility(KeywordAbility.blitz("{4}{B}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/154dc126-67ca-4759-a424-37f0eb52e1fa.jpg?1783923365"
        ruling("2022-04-29", "If you pay the blitz cost to cast a creature spell, that permanent will be sacrificed only if it's still on the battlefield when that triggered ability resolves. If it dies or goes to another zone before then, it will stay where it is.")
        ruling("2022-04-29", "The triggered ability that lets its controller draw a card triggers when it dies for any reason, not just when you sacrifice it during the end step.")
        ruling("2022-04-29", "If a creature enters the battlefield as a copy of or becomes a copy of a creature whose blitz cost was paid, the copy won't have haste, won't be sacrificed, and its controller won't draw a card when it dies.")
        ruling("2022-04-29", "You don't have to attack with the creature with blitz unless another ability says you do.")
        ruling("2022-04-29", "If you choose to pay the blitz cost rather than the mana cost, you're still casting the spell. It goes on the stack and can be responded to and countered. You can cast a creature spell for its blitz cost only if you could cast that creature spell. Most of the time, this means during your main phase when the stack is empty.")
    }
}
