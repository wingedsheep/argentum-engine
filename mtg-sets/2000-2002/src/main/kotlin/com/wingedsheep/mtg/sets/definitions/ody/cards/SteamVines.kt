package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SteamVines = card("Steam Vines") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "When enchanted land becomes tapped, destroy it and this Aura deals 1 damage to that land's " +
        "controller. That player attaches this Aura to a land of their choice."

    auraTarget = TargetObject(filter = TargetFilter.Land)

    triggeredAbility {
        trigger = Triggers.attached.becomesTapped()
        effect = Effects.Destroy(EffectTarget.TriggeringEntity) then
            Effects.DealDamage(1, EffectTarget.ControllerOfTriggeringEntity) then
            Effects.If(
                Conditions.SourceInZone(Zone.BATTLEFIELD),
                Effects.ForEachPlayer(
                    Player.ControllerOfTriggeringEntity,
                    Effects.AttachToChosenHost(
                        EffectTarget.Self, hostFilter = GameObjectFilter.Land, allowCurrentHost = true
                    )
                )
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "223"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3936053-b2ed-49b8-ab69-fe47a972cfe4.jpg?1783945223"
        ruling("2005-08-01", "If there are no other lands to move it to, this card goes to the graveyard as would any Aura that lost the thing it enchants.")
        ruling("2004-10-04", "If this card leaves the battlefield after it triggers but before it resolves, then the trigger will deal damage and destroy the land, but it will not bring this card back to the battlefield.")
        ruling("2004-10-04", "Moving this card to another land does not target the land.")
    }
}
