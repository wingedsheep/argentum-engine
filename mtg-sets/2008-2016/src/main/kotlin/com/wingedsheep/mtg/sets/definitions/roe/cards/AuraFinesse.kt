package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Aura Finesse
 * {U}
 * Instant
 * Attach target Aura you control to target creature.
 * Draw a card.
 *
 * The attach is [Effects.AttachTargetEquipmentToCreature], whose mover handles Auras too: as the
 * spell resolves, an Aura that can't legally enchant the targeted creature (protection, an enchant
 * restriction) stays where it is, and re-attaching to its current host does nothing — either way
 * the card is still drawn, per the rulings.
 */
val AuraFinesse = card("Aura Finesse") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Attach target Aura you control to target creature.\nDraw a card."

    spell {
        val aura = target(TargetFilter(GameObjectFilter.Enchantment.withSubtype(Subtype.AURA).youControl()))
        val creature = target(TargetFilter.Creature)
        effect = Effects.AttachTargetEquipmentToCreature(aura, creature) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "Howard Lyon"
        flavorText = "\"Although armor and auras can be similar, the brains required to use them are worlds apart.\"\n—Zilan, Makindi auramancer"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e398a02-1456-4fae-be75-4231c968bf47.jpg?1783942000"
        ruling(
            "2010-06-15",
            "You may target any Aura you control, and you may target any creature (including one you don't control). Whether the Aura could legally enchant the creature is irrelevant as you're choosing the targets."
        )
        ruling(
            "2010-06-15",
            "If you target an Aura that's attached to a creature, you may also target the creature it's attached to. Aura Finesse won't cause the Aura to move, but you'll still draw a card when it resolves."
        )
        ruling(
            "2010-06-15",
            "As Aura Finesse resolves, if the targeted Aura can't legally enchant the targeted creature (for example, because the Aura is red and the creature has protection from red, or because the Aura has \"enchant creature you control\" and an opponent controls the creature), the spell resolves but the Aura doesn't move. You still draw a card."
        )
        ruling(
            "2010-06-15",
            "As Aura Finesse resolves, if either target is illegal, the spell resolves but the Aura doesn't move. You still draw a card. If both targets are illegal, Aura Finesse doesn't resolve and you don't draw a card."
        )
        ruling("2010-06-15", "You still control the Aura, even if you attach it to a creature you don't control.")
    }
}
