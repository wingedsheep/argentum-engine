package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MassimoTheMagician = card("Massimo, the Magician") {
    manaCost = "{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Cat Wizard"
    power = 3
    toughness = 2
    oracleText = "Whenever Massimo or another creature you control enters, exile up to one target instant or " +
        "sorcery card with mana value 1 from your graveyard. If a card is exiled this way, that creature " +
        "gains \"Whenever this creature deals combat damage to a player, copy the exiled card. You may cast " +
        "the copy without paying its mana cost.\""

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        target(TargetFilter(GameObjectFilter.InstantOrSorcery.manaValue(1).ownedByYou(), zone = Zone.GRAVEYARD), optional = true)
        effect = Effects.Pipeline {
            val targetCard = gather(CardSource.ChosenTargets)
            exile(targetCard)
            val exiled = filter(targetCard, GameObjectFilter.Any.currentlyIn(Zone.EXILE))
            run(Effects.If(whenMatches(exiled),
                Effects.LinkCollectionToPermanent(exiled, EffectTarget.TriggeringEntity) then
                    Effects.GrantTriggeredAbility(
                        TriggeredAbility.create(
                            trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
                            effect = Effects.Pipeline {
                                val linked = gather(CardSource.FromLinkedExile())
                                castOneForFree(copyCards(linked))
                            }
                        ),
                        EffectTarget.TriggeringEntity, Duration.Permanent
                    )
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Jodie Muir"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/bed6b0c6-6e25-4129-9d11-3e80157ddb42.jpg?1796744312"
    }
}
