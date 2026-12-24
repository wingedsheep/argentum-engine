package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RiveteersConfluence = card("Riveteers Confluence") {
    manaCost = "{2}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Sorcery"
    oracleText = "Choose three. You may choose the same mode more than once.\n" +
        "• You draw a card and you lose 1 life.\n" +
        "• Riveteers Confluence deals 1 damage to each creature and planeswalker you don't control.\n" +
        "• You may put a land card from your hand or graveyard onto the battlefield tapped."

    spell {
        modal(chooseCount = 3, allowRepeat = true) {
            mode("Draw a card and lose 1 life") {
                effect = Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller)
            }
            mode("Deal 1 damage to each creature and planeswalker you don’t control") {
                effect = Effects.ForEachInGroup(GroupFilter((GameObjectFilter.Creature or GameObjectFilter.Planeswalker).youDontControl()), Effects.DealDamage(1, EffectTarget.IterationEntity))
            }
            mode("You may put a land card from your hand or graveyard onto the battlefield tapped") {
                effect = Effects.Pipeline {
                    val lands = gather(CardSource.FromMultipleZones(listOf(Zone.HAND, Zone.GRAVEYARD), Player.You, GameObjectFilter.Land))
                    val chosen = chooseUpTo(1, lands, prompt = "Choose a land to put onto the battlefield tapped")
                    move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Vladimir Krisetskiy"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb15ba71-c3b3-4a9f-b000-bd788514211c.jpg?1783923346"
    }
}
