package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EdgarMasterMachinist = card("Edgar, Master Machinist") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Artificer Noble"
    power = 2
    toughness = 4
    oracleText = "Once during each of your turns, you may cast an artifact spell from your graveyard. If you cast a " +
        "spell this way, that artifact enters tapped.\n" +
        "Tools — Whenever Edgar attacks, it gets +X/+0 until end of turn, where X is the greatest mana " +
        "value among artifacts you control."

    staticAbility {
        ability = MayCastFromGraveyard(
            filter = GameObjectFilter.Artifact, duringYourTurnOnly = true, oncePerTurn = true, entersTapped = true
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).maxManaValue(), DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Immanuela Crovius"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/098a8025-6454-45d8-abe3-2c3dada3f582.jpg?1783906346"
        ruling("2025-06-06", "The value of X is calculated only once, as Edgar's last ability resolves.")
        ruling("2025-06-06", "Edgar must be under your control in order to start casting an artifact spell using its first ability, but it doesn't need to stay under your control throughout that process or be under your control as the spell resolves. If, for example, you sacrifice Edgar to pay an additional cost of the spell or Edgar is destroyed in response, the spell will still resolve normally.")
        ruling("2025-06-06", "You must still pay all costs and follow any timing restrictions and permissions for artifact spells you cast from your graveyard this way. Normally, you'll be able to cast them only during your main phase while the stack is empty.")
        ruling("2025-06-06", "If an artifact you control has {X} in its mana cost, X is 0 for the purpose of calculating its mana value.")
    }
}
