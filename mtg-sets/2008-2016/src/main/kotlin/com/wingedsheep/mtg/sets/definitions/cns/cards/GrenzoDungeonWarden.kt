package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GrenzoDungeonWarden = card("Grenzo, Dungeon Warden") {
    manaCost = "{X}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Goblin Rogue"
    power = 2
    toughness = 2
    oracleText = "Grenzo enters with X +1/+1 counters on it.\n" +
        "{2}: Put the bottom card of your library into your graveyard. If it's a creature card with power less than or equal to Grenzo's power, put it onto the battlefield."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.xValue()))

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.Pipeline {
            val card = gather(CardSource.BottomOfLibrary(1, Player.You))
            val buried = moveTracked(card, CardDestination.ToZone(Zone.GRAVEYARD))
            val match = filter(buried, GameObjectFilter.Creature.powerAtMostDynamic(DynamicAmounts.powerOf(EffectTarget.Self)))
            move(match, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Lucas Graciano"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48f98efa-be00-493b-94d0-b7d4968a6399.jpg?1783939371"
        ruling("2021-03-19", "If a replacement effect (such as that of Leyline of the Void) causes the card to be put from your library directly into exile, you'll put it onto the battlefield from exile if it's a creature card with appropriate power.")
        ruling("2021-03-19", "Compare Grenzo's power when the ability resolves with the power of the creature card in your graveyard to determine if you put it onto the battlefield. If Grenzo isn't on the battlefield at this time, use its last known power from when it was on the battlefield.")
        ruling("2021-03-19", "If the card is a creature card with power less than or equal to Grenzo's power, it's put onto the battlefield from your graveyard, not from your library. Players can't attempt to exile it from your graveyard in response.")
    }
}
