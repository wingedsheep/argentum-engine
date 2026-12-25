package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ObscuraConfluence = card("Obscura Confluence") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Instant"
    oracleText = "Choose three. You may choose the same mode more than once.\n" +
        "• Until end of turn, target creature loses all abilities and has base power and toughness 1/1.\n" +
        "• Target creature connives. (Draw a card, then discard a card. If you discarded a nonland card, " +
        "put a +1/+1 counter on that creature.)\n" +
        "• Target player returns a creature card from their graveyard to their hand."

    spell {
        modal(chooseCount = 3, allowRepeat = true) {
            mode("Target creature loses all abilities and becomes 1/1 until end of turn") {
                val t = target(TargetFilter.Creature)
                effect = Effects.RemoveAllAbilities(t) then
                    Effects.SetBasePowerAndToughness(1, 1, t)
            }
            mode("Target creature connives") {
                val t = target(TargetFilter.Creature)
                effect = Effects.Connive(t)
            }
            mode("Target player returns a creature card from their graveyard to their hand") {
                val t = target(Targets.Player)
                effect = Effects.Pipeline {
                    val creatures = gather(Zone.GRAVEYARD, t.asPlayer, GameObjectFilter.Creature)
                    val chosen = chooseExactly(1, creatures, chooser = Chooser.TargetPlayer)
                    toHand(chosen, t.asPlayer)
                }
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Wisnu Tan"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac75648d-a7f8-4bf6-8ba4-c5bd89ba4529.jpg?1783923347"
        ruling("2022-04-29", "If no card is discarded, most likely because that player's hand is empty and an effect says they can't draw cards, the conniving creature does not receive a +1/+1 counter.")
        ruling("2022-04-29", "If a resolving spell or ability instructs a specific creature to connive but that creature has left the battlefield, the creature still connives. If you discard a nonland card this way, you won't put a +1/+1 counter on anything. Abilities that trigger “when [that creature] connives” will trigger.")
        ruling("2022-04-29", "Once an ability that causes a creature to connive begins to resolve, no player may take any other actions until it's done. Notably, opponents can't try to remove the conniving creature after you discard a nonland card but before it receives a counter.")
    }
}
