package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quest for the Holy Relic
 * {W}
 * Enchantment
 * Whenever you cast a creature spell, you may put a quest counter on this enchantment.
 * Remove five quest counters from this enchantment and sacrifice it: Search your library for an
 * Equipment card, put it onto the battlefield, attach it to a creature you control, then shuffle.
 *
 * The payoff is a hand-rolled library search (Runed Crown's shape) so the Equipment that actually
 * entered can be attached: `moveTracked` records it, and Vault 101: Birthday Party's
 * [Effects.AttachToChosenHost] onto a creature you control picks the host at resolution — not
 * targeted, so shroud/hexproof don't stop it — and with no legal host the Equipment simply stays
 * unattached (per the rulings). Shuffle and the library-searched event follow, as in every search.
 */
val QuestForTheHolyRelic = card("Quest for the Holy Relic") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast a creature spell, you may put a quest counter on this enchantment.\n" +
        "Remove five quest counters from this enchantment and sacrifice it: Search your library for an " +
        "Equipment card, put it onto the battlefield, attach it to a creature you control, then shuffle."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature)
        optional = true
        effect = Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.RemoveCounterFromSelf(CounterType.QUEST, 5),
            Costs.SacrificeSelf,
        )
        effect = Effects.Pipeline {
            val equipment = gather(
                CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Any.withSubtype(Subtype.EQUIPMENT.value)),
                search = true,
            )
            val found = chooseUpTo(
                1,
                from = equipment,
                prompt = "Search your library for an Equipment card to put onto the battlefield",
            )
            val entered = moveTracked(found, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            ifNotEmpty(entered) {
                run(Effects.AttachToChosenHost(entered.asTarget, GameObjectFilter.Creature.youControl()))
            }
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
        description = "Remove five quest counters from this enchantment and sacrifice it: Search your " +
            "library for an Equipment card, put it onto the battlefield, attach it to a creature you " +
            "control, then shuffle."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00d6b8bb-ec11-4ded-a7fc-fa4ea0bb96cc.jpg?1783942168"
        ruling(
            "2009-10-01",
            "If you cast a creature spell, Quest for the Holy Relic's triggered ability triggers and goes on the stack on top of it. The triggered ability will resolve before the spell does.",
        )
        ruling(
            "2009-10-01",
            "The activated ability doesn't target the creature the Equipment will be attached to. It may be attached to a creature with shroud, for example. You don't choose which creature it will be attached to until you actually attach it. Once you choose which creature to attach it to, it's too late for players to respond.",
        )
        ruling(
            "2009-10-01",
            "You may activate Quest for the Holy Relic's activated ability even if you control no creatures, or you control no creatures that can be equipped. In that case, you'll simply put the Equipment card you find onto the battlefield without attaching it to anything.",
        )
    }
}
