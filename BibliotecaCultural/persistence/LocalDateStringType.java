

package persistence;

import com.j256.ormlite.field.FieldType;
import com.j256.ormlite.field.SqlType;
import com.j256.ormlite.field.types.BaseDataType;
import com.j256.ormlite.support.DatabaseResults;

import java.lang.reflect.Field;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Conversor entre LocalDate e texto ISO no SQLite.
 *
 * Formato persistido: yyyy-MM-dd.
 */
public class LocalDateStringType extends BaseDataType {

    private static final LocalDateStringType INSTANCE =
        new LocalDateStringType();

    private LocalDateStringType() {
        super(SqlType.STRING);
    }

    public static LocalDateStringType getSingleton() {
        return INSTANCE;
    }

    @Override
    public boolean isValidForField(Field field) {
        return field.getType().equals(LocalDate.class);
    }

    @Override
    public Object javaToSqlArg(
            FieldType fieldType,
            Object javaObject
    ) throws SQLException {

        if (javaObject == null) {
            return null;
        }

        return ((LocalDate) javaObject).toString();
    }

    @Override
    public Object resultToSqlArg(
            FieldType fieldType,
            DatabaseResults results,
            int columnPos
    ) throws SQLException {

        return results.getString(columnPos);
    }

    @Override
    public Object sqlArgToJava(
            FieldType fieldType,
            Object sqlArg,
            int columnPos
    ) throws SQLException {

        if (sqlArg == null) {
            return null;
        }

        return LocalDate.parse(sqlArg.toString());
    }

    @Override
    public Object parseDefaultString(
            FieldType fieldType,
            String defaultStr
    ) {

        if (defaultStr == null || defaultStr.trim().isEmpty()) {
            return null;
        }

        return LocalDate.parse(defaultStr).toString();
    }

    @Override
    public Object resultStringToJava(
            FieldType fieldType,
            String stringValue,
            int columnPos
    ) throws SQLException {

        if (stringValue == null) {
            return null;
        }

        return LocalDate.parse(stringValue);
    }
}
