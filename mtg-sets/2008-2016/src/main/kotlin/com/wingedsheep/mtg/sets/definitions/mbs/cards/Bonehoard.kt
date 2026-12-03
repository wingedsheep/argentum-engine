package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Bonehoard — Mirrodin Besieged #100
 * {4} · Artifact — Equipment
 *
 * Living weapon is Lashwrithe's shape (create the 0/0 Germ, then attach to it); the bonus is
 * Nighthowler's count of creature cards in all graveyards ([Player.Each]), recomputed continuously.
 */
val Bonehoard = card("Bonehoard") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Living weapon (When this Equipment enters, create a 0/0 black Phyrexian Germ " +
        "creature token, then attach this to it.)\n" +
        "Equipped creature gets +X/+X, where X is the number of creature cards in all graveyards.\n" +
        "Equip {2}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 0,
            toughness = 0,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Phyrexian", "Germ"),
            imageUri = "https://cards.scryfall.io/normal/front/7/6/760dcba4-c0f1-4843-9c39-393c629aae8e.jpg?1783941355"
        ) then Effects.AttachEquipment(EffectTarget.PipelineTarget(CREATED_TOKENS, 0))
        description = "Living weapon (When this Equipment enters, create a 0/0 black Phyrexian " +
            "Germ creature token, then attach this to it.)"
    }

    staticAbility {
        val x = DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Creature)
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = x,
            toughnessBonus = x
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e14613bc-0083-48d6-ac10-b2839657e84b.jpg?1783941370"
        ruling("2020-08-07", "The Germ token enters the battlefield as a 0/0 creature and the Equipment becomes attached to it before state-based actions would cause the token to die. Abilities that trigger as the token enters the battlefield see that a 0/0 creature entered the battlefield.")
        ruling("2020-08-07", "If the living weapon trigger causes two Germs to be created (due to an effect such as that of Doubling Season), the Equipment becomes attached to one of them. The other will be put into your graveyard and subsequently cease to exist, unless another effect raises its toughness above 0.")
        ruling("2011-06-01", "The value of X is calculated continuously as the number of creature cards in graveyards changes.")
        ruling("2011-06-01", "If there are no creature cards in any graveyard when Bonehoard's living weapon ability resolves, the Germ will be 0/0 and put into its owner's graveyard.")
        ruling("2011-06-01", "Although creature tokens go to the graveyard before ceasing to exist, they never count as creature cards and won't increase the bonus granted by Bonehoard, however briefly.")
    }
}
