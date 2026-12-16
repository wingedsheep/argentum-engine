package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Oriss, Samite Guardian — Future Sight #28
 * {1}{W}{W} · Legendary Creature — Human Cleric · 1/3
 *
 * {T}: Prevent all damage that would be dealt to target creature this turn.
 * Grandeur — Discard another card named Oriss, Samite Guardian: Target player can't cast spells
 * this turn, and creatures that player controls can't attack this turn.
 *
 * Grandeur is an ability word (no rules meaning). The discard draws from hand, so the Oriss on the
 * battlefield is never a candidate and "another" holds automatically (same shape as Skoa,
 * Embermage). "Creatures that player controls can't attack" is a rule-modifying effect (CR 611.2c),
 * so [Effects.CantAttackGroup] installs it over a live filter: the targeted player is pinned at
 * resolution, and a creature that player gains or casts later this turn can't attack either.
 */
val OrissSamiteGuardian = card("Oriss, Samite Guardian") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Cleric"
    power = 1
    toughness = 3
    oracleText = "{T}: Prevent all damage that would be dealt to target creature this turn.\n" +
        "Grandeur — Discard another card named Oriss, Samite Guardian: Target player can't cast " +
        "spells this turn, and creatures that player controls can't attack this turn."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.PreventDamage(target = creature)
    }

    activatedAbility {
        cost = Costs.Discard(GameObjectFilter.Any.named("Oriss, Samite Guardian"))
        val player = target(Targets.Player)
        effect = Effects.CantCastSpells(player) then
            Effects.CantAttackGroup(GroupFilter(GameObjectFilter.Creature.targetPlayerControls()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Michael Komarck"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a9a3aeb-a316-4b1e-927b-36c3f999f2c3.jpg?1783943123"
    }
}
