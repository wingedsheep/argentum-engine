package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ogre Geargrabber
 * {4}{R}{R}
 * Creature — Ogre Warrior
 * 4/4
 *
 * Whenever this creature attacks, gain control of target Equipment an opponent controls until end
 * of turn. Attach it to this creature. When you lose control of that Equipment, unattach it.
 *
 * The delayed trigger watches the Equipment with no "this turn" limit (`DelayedTriggerExpiry.Never`,
 * fire once): it fires the next time you lose control of it for any reason, including the steal
 * ending in the cleanup step — which then grants priority in that cleanup step (CR 514.3a) — and
 * unattaches it from whatever it is attached to then.
 */
val OgreGeargrabber = card("Ogre Geargrabber") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre Warrior"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature attacks, gain control of target Equipment an opponent " +
        "controls until end of turn. Attach it to this creature. When you lose control of that " +
        "Equipment, unattach it."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val equipment = target(
            TargetFilter(GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT).opponentControls())
        )
        effect = Effects.GainControl(equipment, Duration.EndOfTurn) then
            Effects.AttachTargetEquipmentToCreature(
                equipmentTarget = equipment,
                creatureTarget = EffectTarget.Self
            ) then
            Effects.CreateDelayedTrigger(
                trigger = Triggers.self.controlChanges(ControlChangeDirection.LOST),
                watchedTarget = equipment,
                fireOnce = true,
                expiry = DelayedTriggerExpiry.Never,
                effect = Effects.UnattachEquipment(EffectTarget.TriggeringEntity)
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "99"
        artist = "David Rapoza"
        flavorText = "Long reach, short attention span."
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0f6e2c3-0e0d-47ff-9d92-afc86a8c8aac.jpg?1783941722"

        ruling("2010-10-01", "If the targeted Equipment can't be attached to Ogre Geargrabber for some reason, you'll still gain control of it until end of turn.")
        ruling("2010-10-01", "Any ability of the targeted Equipment that triggers \"whenever equipped creature attacks\" won't trigger. That's because Ogre Geargrabber is already attacking at the time that Equipment becomes attached to it.")
        ruling("2010-10-01", "The delayed triggered ability (\"When you lose control of that Equipment, unattach it\") triggers the next time you lose control of the Equipment for any reason, not just when Ogre Geargrabber's control-changing effect ends. The Equipment will become unattached from whatever creature it happens to be attached to at that time. It doesn't matter if Ogre Geargrabber is still on the battlefield at this time.")
        ruling("2010-10-01", "Ogre Geargrabber's control-changing effect ends during the cleanup step, at the same time that damage marked on permanents is removed. If you still controlled the Equipment at that time, this causes the delayed triggered ability to trigger. It goes on the stack and players can respond (which normally doesn't happen during the cleanup step), then, once that cleanup step ends, another one begins.")
    }
}
