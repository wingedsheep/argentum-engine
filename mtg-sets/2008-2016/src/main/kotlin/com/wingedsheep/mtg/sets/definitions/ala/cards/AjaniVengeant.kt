package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Ajani Vengeant
 * {2}{R}{W}
 * Legendary Planeswalker — Ajani
 * Loyalty 3
 * +1: Target permanent doesn't untap during its controller's next untap step.
 * −2: Ajani deals 3 damage to any target and you gain 3 life.
 * −7: Destroy all lands target player controls.
 *
 * The +1 is the Elvish Hunter shape: an `AbilityFlag.DOESNT_UNTAP` grant bounded by
 * [Duration.UntilAfterAffectedControllersNextUntap], which tracks the permanent and expires after
 * the untap step of whoever controls it then — exactly the ruling about a controller change.
 */
val AjaniVengeant = card("Ajani Vengeant") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Legendary Planeswalker — Ajani"
    startingLoyalty = 3
    oracleText = "+1: Target permanent doesn't untap during its controller's next untap step.\n" +
        "−2: Ajani deals 3 damage to any target and you gain 3 life.\n" +
        "−7: Destroy all lands target player controls."

    loyaltyAbility(+1) {
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.GrantKeyword(
            AbilityFlag.DOESNT_UNTAP,
            permanent,
            Duration.UntilAfterAffectedControllersNextUntap(),
        )
    }

    loyaltyAbility(-2) {
        val any = target(Targets.Any)
        effect = Effects.DealDamage(3, any) then Effects.GainLife(3)
    }

    loyaltyAbility(-7) {
        val player = target(Targets.Player)
        effect = Effects.DestroyAll(GameObjectFilter.Land.targetPlayerControls(player))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "154"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fc108a3-15e5-44ab-a6e2-182b309f9c0c.jpg?1783942548"
        ruling("2008-10-01", "You may target any permanent with Ajani Vengeant's first ability. It doesn't have to be tapped.")
        ruling("2008-10-01", "The first ability tracks the permanent, but not its controller. If the permanent changes controllers before its first controller's next untap step has come around, then it won't untap during its new controller's next untap step.")
    }
}
