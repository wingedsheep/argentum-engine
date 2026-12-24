package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val SwordOfHearthAndHome = card("Sword of Hearth and Home") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2 and has protection from green and from white.\n" +
        "Whenever equipped creature deals combat damage to a player, exile up to one target creature you " +
        "own, then search your library for a basic land card. Put both cards onto the battlefield under " +
        "your control, then shuffle.\n" +
        "Equip {2}"

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantProtection(Color.GREEN, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantProtection(Color.WHITE, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter(GameObjectFilter.Creature.ownedByYou()), optional = true)
        effect = Effects.Pipeline {
            val creature = gather(CardSource.ChosenTargets)
            exile(creature)
            val lands = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.BasicLand), search = true)
            val chosen = chooseUpTo(1, from = lands, prompt = "Search for a basic land card")
            run(Effects.EmitLibrarySearched())
            val both = shufflePile(listOf(creature, chosen))
            move(both, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ShuffleLibrary())
        }
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "238"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a16fabbe-4557-4067-b882-f2e5dbd8b458.jpg?1783926799"
        ruling("2021-06-18", "If you choose a target creature you own and that creature isn't a legal target as the triggered ability tries to resolve, that ability won't resolve and none of its effects will happen. You won't search for a basic land card.")
        ruling("2021-06-18", "As Sword of Hearth and Home's second ability resolves, the land and the creature will enter the battlefield at the same time.")
        ruling("2021-06-18", "If the creature you own is a token, it won't return to the battlefield. It will stay in exile and cease to exist after the ability finishes resolving.")
    }
}
