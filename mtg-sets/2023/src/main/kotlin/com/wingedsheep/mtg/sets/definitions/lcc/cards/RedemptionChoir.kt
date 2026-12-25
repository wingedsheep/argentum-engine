package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val RedemptionChoir = card("Redemption Choir") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Vampire Cleric"
    power = 3
    toughness = 3
    oracleText = "Lifelink\n" +
        "Coven — Whenever this creature enters or attacks, if you control three or more creatures with " +
        "different powers, return target permanent card with mana value 3 or less from your graveyard to " +
        "the battlefield."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).distinctValues(CardNumericProperty.POWER), ComparisonOperator.GTE, 3)
        val t = target(TargetFilter(GameObjectFilter.Permanent.manaValueAtMost(3).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Michele Giorgi"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfe28501-53ac-489d-827e-c70afdc11dcf.jpg?1783913922"
        ruling("2023-11-10", "You must control three or more creatures with different powers at the time the coven ability triggers and at the time the ability tries to resolve. They do not, however, need to be the same set of creatures in both cases.")
        ruling("2023-11-10", "For three creatures to have different powers from one another, each of their powers needs to be different. A 1/1 creature, a 2/1 creature, and another 2/1 creature aren't three creatures with different powers, even though both 2/1 creatures have different power than the 1/1 creature.")
    }
}
