package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

private const val KOTH_EMBLEM = "Mountains you control have '{T}: This land deals 1 damage to any target.'"

/**
 * Koth of the Hammer - {2}{R}{R}
 * Legendary Planeswalker — Koth
 * Starting Loyalty: 3
 *
 * +1: Untap target Mountain. It becomes a 4/4 red Elemental creature until end of turn. It's still a land.
 * −2: Add {R} for each Mountain you control.
 * −5: You get an emblem with "Mountains you control have '{T}: This land deals 1 damage to any target.'"
 *
 * The +1 may target any Mountain, untapped or an opponent's. The −2 is a loyalty ability, not a
 * mana ability: it uses the stack and counts Mountains as it resolves. The emblem's grant is
 * re-evaluated continuously over the Mountains you control at any given time.
 */
val KothOfTheHammer = card("Koth of the Hammer") {
    val mountainPing = grantedActivatedAbility {
        cost = Costs.Tap
        val anyTarget = target(Targets.Any)
        effect = Effects.DealDamage(1, anyTarget)
        description = "{T}: This land deals 1 damage to any target."
    }

    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Planeswalker — Koth"
    startingLoyalty = 3
    oracleText = "+1: Untap target Mountain. It becomes a 4/4 red Elemental creature until end of turn. It's still a land.\n" +
        "−2: Add {R} for each Mountain you control.\n" +
        "−5: You get an emblem with \"$KOTH_EMBLEM\""

    // +1: Untap target Mountain. It becomes a 4/4 red Elemental creature until end of turn. It's still a land.
    loyaltyAbility(+1) {
        val mountain = target(TargetFilter(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN)))
        effect = Effects.Untap(mountain) then Effects.BecomeCreature(
            target = mountain,
            power = 4,
            toughness = 4,
            creatureTypes = setOf("Elemental"),
            colors = setOf(Color.RED.name),
        )
    }

    // −2: Add {R} for each Mountain you control.
    loyaltyAbility(-2) {
        effect = Effects.AddMana(
            Color.RED,
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN)).count()
        )
    }

    // −5: You get an emblem with "Mountains you control have '{T}: This land deals 1 damage to any target.'"
    loyaltyAbility(-5) {
        effect = Effects.CreatePermanentEmblem(
            groupFilter = GroupFilter(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN).youControl()),
            grantedActivatedAbilities = listOf(mountainPing),
            emblemDescription = KOTH_EMBLEM,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "94"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af8b9c79-a161-4d7d-944d-82a44a5f2ab9.jpg?1783941724"
        ruling("2011-01-01", "Koth's first ability can target any Mountain, including an untapped Mountain and/or a Mountain another player controls.")
        ruling("2011-01-01", "If Koth's first ability animates a Mountain that came under your control that turn, it will have \"summoning sickness\" and be unable to attack. It will also be unable to be tapped to activate an ability with the {T} symbol in its cost, such as the Mountain's mana ability or the ability granted to it by Koth's emblem.")
        ruling("2011-01-01", "Loyalty abilities can't be mana abilities. Koth's second ability uses the stack and can be countered or otherwise responded to.")
        ruling("2011-01-01", "Koth's emblem grants an activated ability to each Mountain you control at any given time for the rest of the game.")
    }
}
