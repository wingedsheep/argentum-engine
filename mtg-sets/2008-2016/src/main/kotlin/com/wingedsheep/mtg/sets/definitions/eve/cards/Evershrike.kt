package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Evershrike — Eventide #88
 * {3}{W/B}{W/B} · Creature — Elemental Spirit · 2/2
 *
 * Flying
 * This creature gets +2/+2 for each Aura attached to it.
 * {X}{W/B}{W/B}: Return this card from your graveyard to the battlefield. You may put an Aura card
 * with mana value X or less from your hand onto the battlefield attached to it. If you don't, exile
 * this creature.
 *
 * The bonus is Rabid Wombat's [DynamicAmounts.aurasAttachedToSelf] shape. The graveyard ability
 * keeps the card's entity id across the return (as Llanowar Greenwidow's does), so the Aura is put
 * straight onto it with `attachTo = Self` — no enchant choice and no targeting (CR 303.4f). The
 * offered cards are Auras with mana value at most the activation's X that could legally enchant
 * Evershrike (the "enchant player" ruling); choosing none is the "you may". "If you don't" reads the
 * cards that actually entered: declining, an empty hand, X = 0, or an Aura that couldn't attach (it
 * stays in hand, CR 303.4i) all exile Evershrike — only from the battlefield, so a card that left
 * the graveyard in response isn't chased into another zone.
 */
val Evershrike = card("Evershrike") {
    manaCost = "{3}{W/B}{W/B}"
    colorIdentity = "WB"
    typeLine = "Creature — Elemental Spirit"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "This creature gets +2/+2 for each Aura attached to it.\n" +
        "{X}{W/B}{W/B}: Return this card from your graveyard to the battlefield. You may put an Aura " +
        "card with mana value X or less from your hand onto the battlefield attached to it. If you " +
        "don't, exile this creature."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.aurasAttachedToSelf() * 2,
            toughnessBonus = DynamicAmounts.aurasAttachedToSelf() * 2
        )
    }

    activatedAbility {
        cost = Costs.Mana("{X}{W/B}{W/B}")
        activateFromZone = Zone.GRAVEYARD
        effect = Effects.Pipeline {
            run(Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD))
            val auras = gather(
                CardSource.FromZone(
                    Zone.HAND,
                    Player.You,
                    GameObjectFilter.Enchantment.withSubtype("Aura")
                        .manaValueAtMostX()
                        .couldAttachTo(EffectTarget.Self)
                )
            )
            val chosen = chooseUpTo(
                1,
                from = auras,
                prompt = "You may put an Aura card with mana value X or less onto the battlefield " +
                    "attached to Evershrike. If you don't, Evershrike is exiled.",
                selectedLabel = "Attach to Evershrike",
                remainderLabel = "Keep in hand"
            )
            val attached = moveTracked(
                chosen,
                CardDestination.ToZone(Zone.BATTLEFIELD, Player.You),
                attachTo = EffectTarget.Self
            )
            run(
                Effects.If(
                    condition = Conditions.Not(whenMatches(attached)),
                    then = Effects.Move(EffectTarget.Self, Zone.EXILE, fromZone = Zone.BATTLEFIELD)
                )
            )
        }
        description = "{X}{W/B}{W/B}: Return Evershrike from your graveyard to the battlefield. You may " +
            "put an Aura card with mana value X or less from your hand onto the battlefield attached " +
            "to it. If you don't, exile Evershrike."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "88"
        artist = "Dan Dos Santos"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/499d1789-f7b0-47a1-962e-4c75b23befd5.jpg?1783942675"
        ruling("2008-08-01", "You can activate Evershrike's ability only while it's in your graveyard.")
        ruling(
            "2008-08-01",
            "You can't put an Aura onto the battlefield this way unless that Aura can legally be attached " +
                "to Evershrike. For example, you can't put an Aura card with \"enchant player\" onto the " +
                "battlefield this way."
        )
        ruling(
            "2008-08-01",
            "You can activate Evershrike's ability with X = 0. If you do, you'll return Evershrike to the " +
                "battlefield from your graveyard, then exile it. (There are no Aura cards with mana value 0.)"
        )
        ruling(
            "2008-08-01",
            "You can activate Evershrike's ability even if you have no Auras in your hand, or if you have an " +
                "Aura in your hand that you don't want to put on it or can't put on it. In either case, " +
                "you'll return Evershrike to the battlefield from your graveyard, then exile it. No player " +
                "has the opportunity to cast spells or activate abilities while Evershrike is on the battlefield."
        )
    }
}
