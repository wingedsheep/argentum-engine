package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MazzyTrueswordPaladin = card("Mazzy, Truesword Paladin") {
    manaCost = "{1}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Halfling Knight"
    power = 3
    toughness = 4
    oracleText = "Whenever an enchanted creature attacks one of your opponents, it gets +2/+0 and gains trample " +
        "until end of turn.\n" +
        "Whenever an Aura you control is put into your graveyard from the battlefield, exile it. Until the " +
        "end of your next turn, you may cast that card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.enchanted()).attacks(setOf(AttackPredicate.DefenderIsPlayer))
        triggerRestriction = Conditions.PlayerIsOpponentOf(Player.DefendingPlayer)
        effect = Effects.ModifyStats(2, 0, EffectTarget.TriggeringEntity) then Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.TriggeringEntity)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Enchantment.withSubtype("Aura").youControl().ownedByYou()).dies()
        effect = Effects.Pipeline {
            val aura = moveTracked(storeEntity(EffectTarget.TriggeringEntity), CardDestination.ToZone(Zone.EXILE))
            run(Effects.GrantMayPlayFromExile(aura, MayPlayExpiry.UntilEndOfNextTurn))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "283"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d79c221-e07a-41e1-b92f-dc057802449c.jpg?1783922689"
        ruling("2022-06-10", "In some unusual cases, the Aura put into your graveyard isn't an Aura card. This may happen due to copy effects, for example. In these cases, you'll still exile the card and you may cast it.")
        ruling("2022-06-10", "You must still pay all costs and follow all timing rules when casting the card from exile.")
    }
}
