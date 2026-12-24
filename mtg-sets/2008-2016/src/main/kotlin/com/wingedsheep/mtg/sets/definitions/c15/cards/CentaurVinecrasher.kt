package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CentaurVinecrasher = card("Centaur Vinecrasher") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Plant Centaur"
    power = 1
    toughness = 1
    oracleText = "Trample\n" +
        "This creature enters with a number of +1/+1 counters on it equal to the number of land cards in " +
        "all graveyards.\n" +
        "Whenever a land card is put into a graveyard from anywhere, you may pay {G}{G}. If you do, return " +
        "this card from your graveyard to your hand."

    keywords(Keyword.TRAMPLE)

    replacementEffect(
        EntersWithDynamicCounters(
            count = DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Land)
        )
    )

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.nontoken()).changesZone(to = Zone.GRAVEYARD)
        triggerZone = Zone.GRAVEYARD
        effect = Effects.MayPay(
            cost = Effects.PayMana("{G}{G}"),
            then = Effects.ReturnToHandFromGraveyard(EffectTarget.Self),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Robbie Trevino"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a850343-9071-4095-ad0d-31e8ae5e96ff.jpg?1783938109"
        ruling("2015-11-04", "If Centaur Vinecrasher and a land card are put into your graveyard at the same time, Centaur Vinecrasher's last ability will trigger. It doesn't matter what zone Centaur Vinecrasher was previously in.")
    }
}
