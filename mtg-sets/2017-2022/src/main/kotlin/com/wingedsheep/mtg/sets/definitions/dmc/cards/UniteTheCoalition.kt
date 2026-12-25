package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val UniteTheCoalition = card("Unite the Coalition") {
    manaCost = "{2}{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Instant"
    oracleText = "Choose five. You may choose the same mode more than once.\n" +
        "• Target permanent phases out.\n" +
        "• Target player draws a card.\n" +
        "• Exile target player's graveyard.\n" +
        "• Unite the Coalition deals 2 damage to any target.\n" +
        "• Destroy target artifact or enchantment."

    spell {
        modal(chooseCount = 5, allowRepeat = true) {
            mode("Target permanent phases out.") {
                val t = target(TargetFilter.Permanent)
                effect = Effects.PhaseOut(t)
            }
            mode("Target player draws a card.") {
                val t = target(Targets.Player)
                effect = Effects.DrawCards(1, t)
            }
            mode("Exile target player's graveyard.") {
                val t = target(Targets.Player)
                effect = Effects.Pipeline {
                    val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, t.asPlayer))
                    exile(graveyard, t.asPlayer)
                }
            }
            mode("Unite the Coalition deals 2 damage to any target.") {
                val t = target(Targets.Any)
                effect = Effects.DealDamage(2, t)
            }
            mode("Destroy target artifact or enchantment.") {
                val t = target(TargetFilter.ArtifactOrEnchantment)
                effect = Effects.Destroy(t)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Néstor Ossandón Leal"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5ec8ad6-57ad-4bce-9c5e-a7205d5f4bea.jpg?1783921472"
        ruling("2022-09-09", "Any continuous effects with a “for as long as” duration ignore phased-out objects. If ignoring those objects causes the effect’s conditions to no longer be met, the duration will expire.")
        ruling("2022-09-09", "No player can cast spells or activate abilities in between the modes of a resolving spell. Any abilities that trigger won’t be put onto the stack until Unite the Coalition is done resolving.")
        ruling("2022-09-09", "As a permanent is phased out, Auras and Equipment attached to it also phase out at the same time. Those Auras and Equipment will phase in at the same time that creature does, and they’ll phase in still attached to that permanent.")
        ruling("2022-09-09", "Phasing out doesn’t cause any “leaves the battlefield” abilities to trigger. Similarly, phasing in won’t cause any “enters the battlefield” abilities to trigger.")
        ruling("2022-09-09", "If Unite the Coalition is copied, the effect that creates the copy may allow you to choose new targets, but you can’t choose new modes.")
        ruling("2022-09-09", "Phased-out permanents are treated as though they don’t exist. They can’t be the targets of spells or abilities, their static abilities have no effect on the game, their triggered abilities can’t trigger, they can’t attack or block, and so on.")
        ruling("2022-09-09", "If you choose any mode more than once, you choose the relative order of each of those modes.")
        ruling("2022-09-09", "An attacking or blocking creature that phases out is removed from combat.")
        ruling("2022-09-09", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2022-09-09", "Permanents phase back in during their controller’s untap step, immediately before that player untaps their permanents. Creatures that phase in this way are able to attack and pay a cost of {T} during that turn. If a permanent had counters on it when it phased out, it will have those counters when it phases back in.")
        ruling("2022-09-09", "No matter which combination of modes you choose, you always follow the instructions in the order they are written.")
    }
}
