package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RenegadeBull = card("Renegade Bull") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ox"
    power = 0
    toughness = 5
    oracleText = "Trample\n" +
        "Whenever you cast an instant or sorcery spell, this creature gets +X/+0 until end of turn, where " +
        "X is that spell's mana value.\n" +
        "Whenever this creature attacks, exile up to one target instant or sorcery card from your " +
        "graveyard and copy it. You may cast the copy without paying its mana cost."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.ModifyStats(DynamicAmounts.triggeringSpellManaValue(), DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.InstantOrSorceryInYourGraveyard, optional = true)
        effect = Effects.Pipeline {
            val exiled = moveTracked(gather(CardSource.Entity(t)), CardDestination.ToZone(Zone.EXILE))
            castOneForFree(copyCards(exiled))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Adrián Rodríguez Pérez"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa23e922-f44b-4af8-8ce0-bc1bc1e65bad.jpg?1783903855"
        ruling("2026-03-20", "Renegade Bull's second ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack without resolving.")
        ruling("2026-03-20", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
        ruling("2026-03-20", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the spell.")
        ruling("2026-03-20", "You cast the copy while Renegade Bull's last ability is resolving and still on the stack. You can't wait to cast it later in the turn.")
        ruling("2026-03-20", "If you don't want to cast the copy, you can choose not to; the copy ceases to exist the next time state-based actions are checked.")
        ruling("2026-03-20", "If the spell you cast has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2026-03-20", "For spells on the stack with {X} in their mana costs, use the value chosen for X to determine the spell's mana value.")
    }
}
