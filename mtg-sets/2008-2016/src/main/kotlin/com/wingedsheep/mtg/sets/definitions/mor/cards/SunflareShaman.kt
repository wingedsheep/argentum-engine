package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sunflare Shaman — Morningtide #108
 * {1}{R} · Creature — Elemental Shaman · 2/1
 *
 * {1}{R}, {T}: This creature deals X damage to any target and X damage to itself, where X is the
 * number of Elemental cards in your graveyard.
 *
 * Psionic Entity's "damage to any target, then to itself" shape with X counted at resolution over
 * your graveyard (changelings and Kindred Elemental spells count — the subtype matcher reads
 * Changeling in every zone).
 */
val SunflareShaman = card("Sunflare Shaman") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Shaman"
    oracleText = "{1}{R}, {T}: This creature deals X damage to any target and X damage to itself, " +
        "where X is the number of Elemental cards in your graveyard."
    power = 2
    toughness = 1

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap)
        val target = target(Targets.Any)
        val x = DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Any.withSubtype("Elemental"))
        effect = Effects.DealDamage(x, target) then Effects.DealDamage(x, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "108"
        artist = "Dave Dorman"
        flavorText = "A spark to light the guttered heart."
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6db24aa7-4922-4b39-9964-f76df09cba12.jpg?1783942783"
        ruling(
            "2008-04-01",
            "If Sunflare Shaman leaves the battlefield before its ability resolves, it will still deal " +
                "damage to the target. If Sunflare Shaman is put into your graveyard, it even counts toward " +
                "the amount of damage dealt."
        )
        ruling(
            "2008-04-01",
            "If the target leaves the battlefield or otherwise becomes an illegal target before the ability " +
                "resolves, the ability doesn't resolve and Sunflare Shaman won't deal any damage to itself."
        )
    }
}
