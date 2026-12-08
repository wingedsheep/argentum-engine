package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quietus Spike — Shards of Alara #217
 * {3} · Artifact — Equipment
 *
 * Equipped creature has deathtouch.
 * Whenever equipped creature deals combat damage to a player, that player loses half their life,
 * rounded up.
 * Equip {3}
 *
 * "That player" is the damaged player ([Player.TriggeringPlayer], as on the Swords). The half is
 * read off their life total as the trigger resolves — after the combat damage — so two Spikes
 * halve, then halve the remainder (Havoc Festival's [Effects.LoseHalfLife] shape).
 */
val QuietusSpike = card("Quietus Spike") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has deathtouch.\n" +
        "Whenever equipped creature deals combat damage to a player, that player loses half their life, rounded up.\n" +
        "Equip {3}"

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.LoseHalfLife(
            roundUp = true,
            target = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            lifePlayer = Player.TriggeringPlayer
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "217"
        artist = "Mark Brill"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e90d1b27-fb90-4649-a905-f8e90d4a1852.jpg?1783942533"
        ruling("2008-10-01", "That player loses half their life after combat damage has been subtracted from the player's life total. The amount of life the player loses is determined as the triggered ability resolves.")
        ruling("2008-10-01", "If multiple Quietus Spikes trigger at the same time, that player loses half their life when the first ability resolves, then loses half of the remainder when the next ability resolves, and so on. The player does not lose the same amount each time.")
    }
}
