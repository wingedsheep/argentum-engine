package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val SneakAttack = card("Sneak Attack") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "{R}: You may put a creature card from your hand onto the battlefield. That creature gains haste. " +
        "Sacrifice the creature at the beginning of the next end step."

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.May(Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Creature)
            val chosen = chooseExactly(1, cards)
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.GrantKeyword(Keyword.HASTE, chosen.asTarget, Duration.Permanent))
            run(Effects.CreateDelayedTrigger(
                step = Step.END, expiry = DelayedTriggerExpiry.Never, fireOnce = true,
                effect = Effects.SacrificeTarget(chosen.asTarget), carry = listOf(chosen)
            ))
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "218"
        artist = "Jerry Tiritilli"
        flavorText = "\"Nothin' beat surprise—'cept rock.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d07dc95d-82a8-4a58-8ea2-d4513bd7316d.jpg?1797747426"
        ruling("2020-08-07", "You sacrifice the creature only if you still control it. If that creature has left the battlefield, even if it came back, you don't sacrifice it.")
    }
}
