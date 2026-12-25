package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurseOfClingingWebs = card("Curse of Clinging Webs") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever a nontoken creature enchanted player controls dies, exile it and you create a 1/2 green " +
        "Spider creature token with reach."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().controlledByEnchantedPlayer()).dies()
        effect = Effects.Exile(EffectTarget.TriggeringEntity, fromZone = Zone.GRAVEYARD) then
            Effects.CreateToken(
                power = 1,
                toughness = 2,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Spider"),
                keywords = setOf(Keyword.REACH),
                imageUri = "https://cards.scryfall.io/normal/front/4/1/41bee18a-46d6-4f60-9e19-5fc670a20a4d.jpg?1783925222"
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Marie Magny"
        flavorText = "Clare realized too late why no one ever took the shortcut through the abandoned mill."
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e2d349e-fe5f-4627-84b7-2f01982603d2.jpg?1783925375"
        ruling("2021-09-24", "The controller of Curse of Clinging Webs gets the Spider token. This may not be the same player as the enchanted player.")
        ruling("2021-09-24", "Exiling the card isn't required to get the Spider token. You just do so if you can. If that card isn't in its owner's graveyard as the ability is resolving, you just create the Spider token.")
    }
}
