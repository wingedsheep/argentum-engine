package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkarrganFirebird = card("Skarrgan Firebird") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phoenix"
    power = 3
    toughness = 3
    oracleText = "Bloodthirst 3 (If an opponent was dealt damage this turn, this creature enters with three +1/+1 counters on it.)\n" +
        "Flying\n" +
        "{R}{R}{R}: Return this card from your graveyard to your hand. Activate only if an opponent was dealt damage this turn."

    replacementEffect(Patterns.Mechanic.bloodthirst(3))
    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{R}{R}{R}")
        activateFromZone = Zone.GRAVEYARD
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.OpponentWasDealtDamageThisTurn))
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61c51e46-3236-41ee-913e-f253f218067c.jpg"
        ruling("2006-02-01", "You can activate Skarrgan Firebird's last ability if an opponent was dealt damage by any source, even if you didn't control that source.")
    }
}
