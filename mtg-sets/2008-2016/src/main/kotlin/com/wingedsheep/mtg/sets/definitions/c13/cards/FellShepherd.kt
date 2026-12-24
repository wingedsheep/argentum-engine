package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val FellShepherd = card("Fell Shepherd") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Avatar"
    power = 8
    toughness = 6
    oracleText = "Whenever this creature deals combat damage to a player, you may return to your hand all creature " +
        "cards that were put into your graveyard from the battlefield this turn.\n" +
        "{B}, Sacrifice another creature: Target creature gets -2/-2 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(
            Effects.Pipeline {
                val fallen = gather(
                    CardSource.FromZone(
                        zone = Zone.GRAVEYARD,
                        player = Player.You,
                        filter = GameObjectFilter.Creature.putIntoGraveyardFromBattlefieldThisTurn(),
                    )
                )
                toHand(fallen)
            },
            prompt = "Return all creature cards put into your graveyard from the battlefield this turn?",
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.SacrificeAnother(GameObjectFilter.Creature))
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-2, -2, creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Brad Rigney"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afd27b8d-3c1f-401b-aad1-268a7aa79f0f.jpg?1783939676"
        ruling("2013-10-17", "You can choose a creature as the target of the last ability and sacrifice that same creature to activate the ability.")
        ruling("2013-10-17", "Creatures dealt lethal damage at the same time Fell Shepherd deals combat damage to a player will also be returned to your hand from your graveyard. If Fell Shepherd is such a creature (perhaps because it gained trample, attacked a player, and was blocked), it will be one of the creature cards returned to your hand.")
        ruling("2013-10-17", "Creature cards that were put into your graveyard from any zone other than the battlefield, such as a card that was discarded, won’t return to your hand.")
    }
}
