package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PredatorsHour = card("Predators' Hour") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Until end of turn, creatures you control gain menace and \"Whenever this creature deals combat " +
        "damage to a player, exile the top card of that player's library face down. You may look at and " +
        "play that card for as long as it remains exiled, and you may spend mana as though it were mana of " +
        "any color to cast that spell.\""

    spell {
        val steal = TriggeredAbility.create(
            trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
            effect = Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(1, Player.TriggeringPlayer))
                val exiled = moveTracked(
                    top, CardDestination.ToZone(Zone.EXILE, Player.TriggeringPlayer),
                    faceDown = FaceDownMode.HIDDEN,
                    lookableInExile = true
                )
                run(Effects.GrantMayPlayFromExile(
                    exiled, MayPlayExpiry.Permanent, withAnyManaColor = true
                ))
            }
        )
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.GrantKeyword(Keyword.MENACE, EffectTarget.IterationEntity) then
                Effects.GrantTriggeredAbility(steal, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Tomas Duchek"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/dea6d749-d2a9-43f0-8ab4-ff83ba294564.jpg?1783925002"
        ruling("2021-11-19", "You must pay all costs to play cards exiled this way, and you must follow all normal timing permissions and restrictions. For example, if you play a land this way, you may do so only during your main phase while the stack is empty and only if you haven't yet played a land (unless another effect allows you to play additional lands).")
    }
}
