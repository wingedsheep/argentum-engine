package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.TransformPermanent
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Nim Deathmantle — Scars of Mirrodin #188
 * {2} · Artifact — Equipment
 *
 * Equipped creature gets +2/+2, has intimidate, and is a black Zombie.
 * Whenever a nontoken creature is put into your graveyard from the battlefield, you may pay {4}.
 * If you do, return that card to the battlefield and attach this Equipment to it.
 * Equip {4}
 *
 * - "Is a black Zombie" *replaces* the equipped creature's colors and creature types (ruling), so it
 *   is a [TransformPermanent] setting colors (layer 5) and creature subtypes (layer 4) only — card
 *   types and non-creature subtypes stay, as on Ichthyomorphosis.
 * - "Your graveyard" is ownership (CR 400.3), so the trigger filters `ownedByYou`, not control.
 * - The Oracle's "if you do" is the {4} payment ([Effects.MayPay]). You may pay even if the card has
 *   left the graveyard; the move is `fromZone = GRAVEYARD`, so nothing returns then, and the attach
 *   is a no-op because the card isn't on the battlefield.
 * - The attach goes through `AttachTargetEquipmentToCreature`, which checks attach legality: a
 *   returned card the Deathmantle can't equip (a noncreature artifact, protection from artifacts)
 *   still returns, and the Deathmantle stays where it was (ruling). The card keeps its id across
 *   the zone change, so `TriggeringEntity` names the returned permanent.
 */
val NimDeathmantle = card("Nim Deathmantle") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2, has intimidate, and is a black Zombie. (A creature " +
        "with intimidate can't be blocked except by artifact creatures and/or creatures that share a " +
        "color with it.)\n" +
        "Whenever a nontoken creature is put into your graveyard from the battlefield, you may pay {4}. " +
        "If you do, return that card to the battlefield and attach this Equipment to it.\n" +
        "Equip {4}"

    staticAbility {
        ability = ModifyStats(2, 2)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INTIMIDATE)
    }

    staticAbility {
        ability = TransformPermanent(
            setColors = setOf(Color.BLACK),
            setCreatureSubtypes = setOf(Subtype.ZOMBIE.value),
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().ownedByYou()).dies()
        effect = Effects.MayPay(
            cost = ManaCost.parse("{4}"),
            // The Oracle's "if you do" is the {4} payment (MayPay). The attach is a no-op when the
            // card didn't make it to the battlefield (AttachmentMover.canAttach needs both there).
            then = Effects.Move(EffectTarget.TriggeringEntity, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD) then
                Effects.AttachTargetEquipmentToCreature(
                    equipmentTarget = EffectTarget.Self,
                    creatureTarget = EffectTarget.TriggeringEntity,
                ),
        )
        description = "Whenever a nontoken creature is put into your graveyard from the battlefield, you " +
            "may pay {4}. If you do, return that card to the battlefield and attach this Equipment to it."
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "188"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f638bd96-8424-461f-87bf-4b7a7153fd35.jpg?1783941702"
        ruling("2011-01-01", "Once Nim Deathmantle returns a card from your graveyard to the battlefield, " +
            "it will remain on the battlefield indefinitely, even if Nim Deathmantle becomes unattached from it.")
        ruling("2011-01-01", "Nim Deathmantle's color-changing and type-changing effects override the " +
            "equipped creature's previous colors and creature types. After Nim Deathmantle becomes equipped " +
            "to a creature, that creature will be a black Zombie, not any other colors or creature types.")
        ruling("2011-01-01", "If the nontoken creature that caused Nim Deathmantle's second ability to " +
            "trigger is somehow removed from your graveyard before that ability resolves, you may still pay " +
            "{4} as it resolves. Even if you do, however, no card will be returned to the battlefield.")
        ruling("2011-01-01", "Nim Deathmantle's second ability may return a card it can't equip to the " +
            "battlefield. If you pay {4} as it resolves, you'll return that card to the battlefield. However, " +
            "Nim Deathmantle can't equip it, so Nim Deathmantle remains attached to whatever it was already " +
            "equipping (or, if it was unattached, it remains so).")
    }
}
