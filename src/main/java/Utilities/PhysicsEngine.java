package Utilities;

public class PhysicsEngine {

    // Constantes físicas
    private static final double GRAVITY = 9.81; // m/s^2
    private static final double ROLLING_RESISTANCE_COEFFICIENT = 0.002; // Coeficiente genérico para aço-aço
    private static final double AIR_DENSITY = 1.225; // kg/m^3 (nível do mar)
    private static final double DRAG_COEFFICIENT = 0.5; // Aproximação para comboios de carga
    private static final double FRONTAL_AREA = 10.0; // m^2 (Estimativa)

    /**
     * Calcula o tempo necessário para percorrer uma distância com base na dinâmica
     * do comboio.
     * Assume aceleração constante por simplicidade em segmentos curtos ou
     * velocidade terminal.
     *
     * @param distanceMeters  Distância do segmento em metros
     * @param totalPowerWatts Potência total das locomotivas em Watts
     * @param totalMassKg     Massa total do comboio em Kg
     * @param initialSpeedMs  Velocidade inicial em m/s
     * @param speedLimitMs    Limite de velocidade do segmento em m/s
     * @param gradientGrade   Inclinação em percentagem (ex: 1.5 = 1.5%) - Positivo
     *                        sobe, Negativo desce
     * @return Tempo em segundos para percorrer a distância
     */
    public static double calculateTravelTime(double distanceMeters, double totalPowerWatts, double totalMassKg,
            double initialSpeedMs, double speedLimitMs, double gradientGrade) {

        // 1. Calcular Forças Resistivas (Assumindo velocidade média para simplicidade
        // inicial)
        // Se a velocidade inicial for 0, usamos uma velocidade alvo pequena para
        // arrancar
        double targetSpeed = (initialSpeedMs > 0) ? initialSpeedMs : 5.0;

        // Resistência ao rolamento: Fr = Cr * m * g
        double rollingResistance = ROLLING_RESISTANCE_COEFFICIENT * totalMassKg * GRAVITY;

        // Resistência aerodinâmica: Fa = 0.5 * rho * Cd * A * v^2
        double airResistance = 0.5 * AIR_DENSITY * DRAG_COEFFICIENT * FRONTAL_AREA * (targetSpeed * targetSpeed);

        // Resistência da gravidade (Inclinação): Fg = m * g * sin(theta) ~ m * g *
        // (grade/100)
        double gradientResistance = totalMassKg * GRAVITY * (gradientGrade / 100.0);

        double totalResistance = rollingResistance + airResistance + gradientResistance;

        // 2. Calcular Força Trativa disponível (Tractive Effort)
        // Potência = Força * Velocidade => Força = Potência / Velocidade
        // Proteção div/0
        double tractiveForce;
        if (targetSpeed < 1.0) {
            // Em baixas velocidades, a força é limitada pela aderência (assumindo
            // coeficiente ~0.3)
            tractiveForce = totalMassKg * GRAVITY * 0.3;
        } else {
            tractiveForce = totalPowerWatts / targetSpeed;
        }

        // 3. Força Resultante e Aceleração
        double netForce = tractiveForce - totalResistance;
        double acceleration = netForce / totalMassKg;

        // 4. Cinemática: d = v0*t + 0.5*a*t^2
        // Se aceleração for muito pequena (velocidade constante ou limitada pela
        // potência/limite)

        // 4. Cinemática com limite de velocidade (Cruise phase)
        double time = 0;

        if (acceleration > 0.001) {
            // Tempo para atingir a velocidade limite: vf = vi + a*t => t = (vf - vi) / a
            double timeToLimit = (speedLimitMs - initialSpeedMs) / acceleration;

            if (timeToLimit < 0) {
                // Já estamos acima do limite?? Deveríamos estar a travar.
                // Assumir velocidade constante = speedLimit (ou vi)
                time = distanceMeters / initialSpeedMs;
            } else {
                // Distância percorrida até atingir o limite: d = vi*t + 0.5*a*t^2
                double distToLimit = (initialSpeedMs * timeToLimit) + (0.5 * acceleration * timeToLimit * timeToLimit);

                if (distToLimit >= distanceMeters) {
                    // Nunca atinge o limite dentro deste segmento
                    // d = vi*t + 0.5*a*t^2 => 0.5a*t^2 + vi*t - d = 0
                    // t = (-vi + sqrt(vi^2 + 2*a*d)) / a
                    double delta = (initialSpeedMs * initialSpeedMs) + (2 * acceleration * distanceMeters);
                    time = (-initialSpeedMs + Math.sqrt(delta)) / acceleration;
                } else {
                    // Atinge o limite e segue a velocidade constante
                    double cruiseDist = distanceMeters - distToLimit;
                    double cruiseTime = cruiseDist / speedLimitMs;
                    time = timeToLimit + cruiseTime;
                }
            }
        } else if (Math.abs(acceleration) <= 0.001) {
            // Velocidade constante
            double v = Math.max(initialSpeedMs, 0.1);
            time = distanceMeters / v;
        } else {
            // Desaceleração (a < 0)
            // Verificar se para antes do fim
            double vFinalSq = (initialSpeedMs * initialSpeedMs) + (2 * acceleration * distanceMeters);
            if (vFinalSq <= 0) {
                // Para no meio. Tempo até parar? t = -vi/a
                // Mas bloqueia a linha? Retornar tempo até parar (e um aviso?)
                time = -initialSpeedMs / acceleration;
                // Na prática o comboio ficaria parado lá.
                // Vamos retornar o tempo até parar + penalidade?
                // Ou apenas tempo até parar.
            } else {
                // Chega ao fim com velocidade reduzida
                // d = ... t = (-vi + sqrt(...)) / a?
                // Atenção: a é negativo.
                // t = (-vi - sqrt(vi^2 + 2ad)) / a ? (Solução positiva)
                double delta = (initialSpeedMs * initialSpeedMs) + (2 * acceleration * distanceMeters);
                // a < 0. delta < vi^2. sqrt(delta) < vi.
                // -vi + sqrt(delta) é negativo. div por negativo => positivo.
                time = (-initialSpeedMs - Math.sqrt(delta)) / acceleration;
                // Espera, formula quadratica: (-b +/- sqrt)/2a. Aqui 0.5a -> a.
                // Correcto: (-vi +/- sqrt)/a.
                // Se a < 0: divisor negativo.
                // numerador (-vi - sqrt) é mais negativo. Resultado maior.
                // numerador (-vi + sqrt) é menos negativo. Resultado menor.
                // Queremos o menor t positivo?
                // Vamos usar a standard: t = (-vi + sqrt(delta))/a <- Se a<0 e delta>0
                // Ex: vi=10, a=-1, d=10. delta=100-20=80. sqrt=8.94.
                // t = (-10 + 8.94)/-1 = -1.06/-1 = 1.06s.
                // t2 = (-10 - 8.94)/-1 = 18.94s.
                // Qual é o correto? O primeiro é o tempo para chegar à posição d na "ida"?
                // d(1.06) = 10*1.06 - 0.5*1*1.12 = 10.6 - 0.56 = 10.04. Correct.
                // d(18.94) = 189 - 0.5*358 = 189 - 179 = 10.
                // O primeiro tempo é o correto (primeira vez que passa lá).
                time = (-initialSpeedMs + Math.sqrt(delta)) / acceleration;
            }
        }

        return time;
    }

    /**
     * Versão simplificada sem inclinação (assume plano)
     */
    public static double calculateTravelTime(double distanceMeters, double totalPowerWatts, double totalMassKg,
            double initialSpeedMs, double speedLimitMs) {
        return calculateTravelTime(distanceMeters, totalPowerWatts, totalMassKg, initialSpeedMs, speedLimitMs, 0.0);
    }
}
