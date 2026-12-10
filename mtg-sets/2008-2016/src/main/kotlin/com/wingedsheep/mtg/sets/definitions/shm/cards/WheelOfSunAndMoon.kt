package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Wheel of Sun and Moon — Shadowmoor #243.
 * {G/W}{G/W} · Enchantment — Aura
 *
 * Enchant player
 * If a card would be put into enchanted player's graveyard from anywhere, instead that card is
 * revealed and put on the bottom of that player's library.
 *
 * Leyline of the Void's [RedirectZoneChange] scoped to the enchanted player's ownership
 * (`ownedBy(PlayerRef(EnchantedPlayer))`), sent to the bottom of the owner's library. Tokens aren't
 * cards, so they still go to the graveyard (and still die).
 */
val WheelOfSunAndMoon = card("Wheel of Sun and Moon") {
    manaCost = "{G/W}{G/W}"
    colorIdentity = "GW"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant player\nIf a card would be put into enchanted player's graveyard from anywhere, " +
        "instead that card is revealed and put on the bottom of that player's library."

    auraTarget = Targets.Player

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.LIBRARY,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Any.nontoken().ownedBy(EffectTarget.PlayerRef(Player.EnchantedPlayer)),
                to = Zone.GRAVEYARD,
            ),
            placement = ZonePlacement.Bottom,
            reveal = true,
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "243"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Every life ends, but life itself never does."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55976e4b-718f-44b2-b93d-de5f75dc3bbe.jpg?1783942713"
    }
}
