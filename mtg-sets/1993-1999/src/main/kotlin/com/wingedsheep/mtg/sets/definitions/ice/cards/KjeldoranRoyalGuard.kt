package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kjeldoran Royal Guard — Ice Age #38
 * {3}{W}{W} · Creature — Human Soldier · 2/5
 *
 * {T}: All combat damage that would be dealt to you by unblocked creatures this turn is dealt to
 * this creature instead.
 *
 * A turn-long redirection shield keyed to a class of sources: whether an attacker is unblocked is
 * judged when its combat damage would be dealt, so activating before blockers still catches every
 * attacker that ends up unblocked. Blocked attackers, noncombat damage and damage to your other
 * permanents are untouched; the shield ends if the Guard leaves the battlefield.
 */
val KjeldoranRoyalGuard = card("Kjeldoran Royal Guard") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 5
    oracleText = "{T}: All combat damage that would be dealt to you by unblocked creatures this turn is " +
        "dealt to this creature instead."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(EffectTarget.Controller),
            redirectTo = EffectTarget.Self,
            scope = RedirectScope.CONTINUOUS,
            sourceFilter = GameObjectFilter.Creature.unblocked(),
            damageType = DamageType.Combat
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Allen Williams"
        flavorText = "\"Honorable in battle, generous in death.\"\n—Motto of the Kjeldoran Royal Guard"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/66343008-c38a-48a9-b767-fd2243103690.jpg?1783947522"
    }
}
