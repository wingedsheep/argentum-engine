package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TimotharBaronOfBats = card("Timothar, Baron of Bats") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Vampire Noble"
    power = 4
    toughness = 4
    oracleText = "Ward—Discard a card.\n" +
        "Whenever another nontoken Vampire you control dies, you may pay {1} and exile it. If you do, " +
        "create a 1/1 black Bat creature token with flying. It gains \"When this token deals combat damage " +
        "to a player, sacrifice it and return the exiled card to the battlefield tapped.\""

    keywordAbility(KeywordAbility.Ward(WardCost.Discard()))

    val bat = grantedTriggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val linked = gather(CardSource.FromLinkedExile())
            run(Effects.SacrificeTarget(EffectTarget.Self))
            move(linked, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
        }
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().nontoken().withSubtype("Vampire")).dies()
        effect = Effects.If(
            Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD)),
            Effects.MayPay(
                cost = ManaCost.parse("{1}"),
                then = Effects.IfYouDo(
                    action = Effects.Exile(EffectTarget.TriggeringEntity, fromZone = Zone.GRAVEYARD),
                    then = Effects.Pipeline {
                        run(Effects.CreateToken(
                            power = 1, toughness = 1, colors = setOf(Color.BLACK),
                            creatureTypes = setOf("Bat"), keywords = setOf(Keyword.FLYING),
                            imageUri = "https://cards.scryfall.io/normal/front/5/5/55368a15-e45b-4407-9c03-1b17bf84607a.jpg?1783924702"
                        ))
                        val exiled = gather(CardSource.Entity(EffectTarget.TriggeringEntity))
                        run(Effects.ForEachInCollection(
                            CollectionSlot.CreatedTokens,
                            Effects.LinkCollectionToPermanent(exiled, EffectTarget.IterationEntity) then
                                Effects.GrantTriggeredAbility(bat, EffectTarget.IterationEntity, Duration.Permanent)
                        ))
                    },
                    successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.EXILED)
                )
            )
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a148447f-e3bd-4a49-a802-4d489f3c50d9.jpg?1783925008"
        ruling("2021-11-19", "Timothar's last ability is linked to the ability it grants the Bat token. If a replacement effect causes you to create more than one Bat token with this effect, they will all have that linked ability, and the exiled card will be returned to the battlefield if any of them deals combat damage to a player.")
        ruling("2021-11-19", "If the exiled card is somehow no longer in exile when the Bat token's triggered ability resolves, you will still sacrifice the Bat token.")
        ruling("2021-11-19", "The controller of the Bat token as it deals combat damage to a player will be the controller of its triggered ability, and the exiled card will be returned to the battlefield under that player's control.")
        ruling("2021-11-19", "Timothar's last ability triggers when any nontoken Vampire you control dies, not just nontoken Vampires you own. If you control Timothar and another player's nontoken Vampire and that Vampire dies, you may pay {1} to exile that card from their graveyard.")
        ruling("2021-11-19", "If you can't exile the card, perhaps because another effect moved the card before the triggered ability started resolving, you can't pay {1} and won't create a token.")
        ruling("2021-11-19", "If another creature enters the battlefield as a copy of the Bat token or another effect creates a copy of the Bat token, it will not have the triggered ability granted by Timothar.")
        ruling("2021-11-19", "The ability of each Bat token you create refers only to the card you exile during the resolution of the ability that created that token. When it deals combat damage to a player, you return only that card to the battlefield, not any other card exiled by Timothar.")
    }
}
